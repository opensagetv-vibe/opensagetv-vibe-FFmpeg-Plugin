package org.opensagetv.vibe.ffmpeg;

/** Shared MIM control-layer policy. Clients report reserve, never a bandwidth
 * estimate. No timers, threads, files, player calls or mutations live here.
 * Exact producer owners validate health and execute the existing rate/handoff
 * protocol; only their client may acknowledge actual replacement frames. */
public final class BufferAdaptiveController {
    // Weak, bounded commissioning directory. Handles are NOT media/session
    // credentials. No filesystem, encoder or global INI mutation is exposed.
    private static final java.util.Map<BufferAdaptiveController,String> TESTS=new java.util.WeakHashMap<BufferAdaptiveController,String>();
    private final String testId=java.util.UUID.randomUUID().toString().replace("-","");
    private long testSeen,testUntil,testRevision;
    private int testTarget,testCurrent;
    private boolean testEligible,testIssued;
    private final int minimum,maximum;
    private final boolean inPlace;
    private long last=-1,reserve=-1,highWater,cooldown,lastReport,recoveryAnchor=-1,pressureAt=-1;
    private int low,high,samples,attempts;
    // Successful quality changes are not failures. Keep one advice pending
    // until its current eligible owner reports the new actual rate. Count only
    // consecutive unconfirmed switching attempts, not lifetime successes.
    private int handoffFailures,pendingFrom,pendingTarget,testAttempts;
    private long pendingTick=-1,pendingObservedMs;
    private static final long HANDOFF_OBSERVATION_MS=60000;
    private String reason="warming-up";
    private int stableRate,stableCandidate,stableSamples;
    private long stableAt=-1;
    public static int protocolVersion(){return 1;}
    /** Optional lifecycle policy; old clients retain their original observe behavior. */
    public static int startupPolicyVersion(){return 1;}
    public static int startupBitrate(int minimum,int maximum){
        if(minimum<250||maximum>50000||minimum>maximum)throw new IllegalArgumentException("invalid_bitrate_range");
        // Remote-first seed, not a bandwidth estimate. Respect an explicit
        // minimum; never alter resolution, steady reserve or saved maximum.
        return Math.max(minimum,Math.min(maximum,Math.max(1000,Math.min(2000,maximum/4/50*50))));
    }
    public synchronized int restartBitrate(long now,int confirmedCurrent){
        int seed=startupBitrate(minimum,maximum);
        int current=confirmedCurrent>=minimum&&confirmedCurrent<=maximum?confirmedCurrent:0;
        boolean recent=stableAt>=0&&now>=stableAt&&now-stableAt<=120000;
        int safe=recent?stableRate:seed;
        // Never raise a rate already reduced by pressure just to seek. A
        // recent healthy rate survives epoch(), but never a new controller.
        return current>0?Math.min(current,safe):safe;
    }
    public static boolean producerReady(long published,long position,long progressAge,boolean complete){
        // The browser may already have fetched EVERY published segment. That
        // does not make a healthy producer unavailable. Require output ahead
        // of playback plus actual recent publication, not extra un-fetched data.
        return producerReady(published,position,progressAge,complete,false);
    }
    /** In-place updates do not replace the producer or consume a handoff reserve.
     * Still require real output ahead and fresh progress; this is not permission
     * to adapt a stalled, unknown or failed producer. Older callers keep 5s. */
    public static boolean producerReady(long published,long position,long progressAge,boolean complete,boolean sameEncoder){
        return position>=0&&published>position&&published-position>(sameEncoder?1000:5000)
            &&(complete||progressAge>=0&&progressAge<=10000);
    }
    public BufferAdaptiveController(int min,int max,boolean sameEncoder){
        if(min<250||max>50000||min>max)throw new IllegalArgumentException("invalid_bitrate_range");
        minimum=min;maximum=max;inPlace=sameEncoder;
    }
    public synchronized void epoch(){last=reserve=recoveryAnchor=pressureAt=-1;highWater=0;low=high=0;stableCandidate=stableSamples=0;reason="warming-up";}
    public synchronized int observe(long now,long report,long bufferMs,boolean buffering,boolean eligible,boolean producerReady,int current){
        if(report<=lastReport){reason="stale-report";return 0;}lastReport=report;
        long clock=System.nanoTime()/1000000L;
        testSeen=clock;testCurrent=current;testEligible=eligible&&producerReady&&bufferMs>=0&&bufferMs<=600000&&pendingTarget==0;
        synchronized(TESTS){if(TESTS.containsKey(this)||TESTS.size()<32)TESTS.put(this,testId);}
        expireTest(clock);
        if(!eligible||!producerReady||bufferMs<0||bufferMs>600000||current<250||current>maximum){pendingTick=-1;epoch();reason=!eligible?"ineligible":!producerReady?"producer-unavailable":"unknown-buffer";return 0;}
        if(!inPlace&&pendingTarget>0){
            if(current==pendingTarget){
                clearPending();handoffFailures=0;
            }else if(current!=pendingFrom){
                // A separately chosen rate/source superseded this advice.
                // It is neither confirmation nor evidence of encoder failure.
                clearPending();epoch();reason="handoff-superseded";return 0;
            }else{
                // Pauses, missing reports and unready producers are not failed
                // handoffs. Only prompt eligible observations spend this budget.
                if(pendingTick>=0&&now>=pendingTick&&now-pendingTick<=10000)
                    pendingObservedMs+=now-pendingTick;
                pendingTick=now;
                if(pendingObservedMs<HANDOFF_OBSERVATION_MS){reason="handoff-awaiting-result";return 0;}
                handoffFailures++;clearPending();epoch();reason="handoff-unconfirmed";return 0;
            }
        }
        if(testTarget>0){
            low=high=0;
            if(testIssued||current==testTarget){reason=current==testTarget?"test-override-observed":"test-override-awaiting-result";return 0;}
            if(!inPlace&&testAttempts>=2){reason="test-handoff-budget";return 0;}
            testIssued=true;testAttempts++;attempts++;reason="test-override-requested";return testTarget;
        }
        if(!inPlace&&handoffFailures>=2){epoch();reason="handoff-failure-budget";return 0;}
        if(last>=0&&now-last<3000)return 0;
        if(last>=0&&now-last>10000)epoch();
        boolean falling=reserve>=0&&bufferMs<reserve-250;
        // ADAPT-005: a one-segment dip in a healthy paced6-8s reserve is
        // not proof that its learned rate failed. Keep memory until real
        // starvation/near-empty drain or the existing repeated-pressure
        // detector disproves it. Never falsify the client's buffer report.
        if(buffering||falling&&bufferMs<5000)stableAt=-1;
        if(!buffering&&!falling&&bufferMs>=5000){
            if(stableCandidate!=current){stableCandidate=current;stableSamples=0;}
            if(++stableSamples>=3){stableRate=current;stableAt=now;}
        }else stableCandidate=stableSamples=0;
        highWater=Math.max(highWater,bufferMs);reserve=bufferMs;last=now;samples++;
        // A single segment refill below5s is not recovery from recurring
        // starvation. Preserve recent *observed* pressure, without counting
        // the refill as another event or inventing pressure from stable low
        // reserve. Ten seconds without pressure, healthy reserve or epoch()
        // clears the history; cooldowns and three-event threshold stay intact.
        if(pressureAt>=0&&now-pressureAt>10000){low=0;pressureAt=-1;}
        if(buffering&&bufferMs<5000||falling&&bufferMs<8000){low++;pressureAt=now;}
        else if(bufferMs>=5000){low=0;pressureAt=-1;}
        if(low>=3)stableAt=-1;
        int next=Math.min(maximum,Math.max(minimum,current*5/4/50*50));
        // Segment-sized refill oscillation is not sustained drain. Comparing
        // adjacent reports with a250ms threshold reset recovery forever on a
        // healthy30s buffer. Require ten high-reserve samples and bound the
        // cumulative loss across that window instead (not just each delta).
        // Responsive Direct HLS is deliberately paced about6s ahead. An8s
        // absolute requirement can never qualify that healthy stream. Keep
        // at least5s reserve plus relative high-water/window stability instead
        // of inflating the producer burst or the client's startup buffer.
        boolean recovery=!buffering&&bufferMs>=5000&&bufferMs>=highWater*3/4&&next>current;
        if(!recovery){high=0;recoveryAnchor=-1;}
        else if(high==0||bufferMs<recoveryAnchor-1500){high=1;recoveryAnchor=bufferMs;}
        else high++;
        reason=now<cooldown?"cooldown":low>0?"buffer-draining":high>0?"buffer-recovering":"buffer-stable";
        if(now<cooldown)return 0;
        int target=low>=3?Math.max(minimum,current*3/4/50*50):high>=10?next:0;
        if(target<=0||target==current||low>=3&&target>current)return 0;
        cooldown=now+(target>current?60000:inPlace?20000:60000);low=high=0;attempts++;
        if(!inPlace){pendingFrom=current;pendingTarget=target;pendingTick=now;pendingObservedMs=0;}
        reason=target>current?"stable-buffer-recovery":"buffer-pressure";return target;
    }
    public synchronized String json(long report,int target){return "{\"revision\":1,\"available\":true,\"reportId\":"+report+",\"targetKbps\":"+target+
        ",\"minimumKbps\":"+minimum+",\"maximumKbps\":"+maximum+",\"method\":\"buffer-only\",\"reason\":\""+reason+"\",\"samples\":"+samples+",\"attempts\":"+attempts+",\"handoffFailures\":"+handoffFailures+",\"handoffPending\":"+(pendingTarget>0)+",\"handoffTargetKbps\":"+pendingTarget+",\"reserveMs\":"+reserve+",\"testSessionId\":\""+testId+"\"}";}
    private void clearPending(){pendingFrom=pendingTarget=0;pendingTick=-1;pendingObservedMs=0;}
    private void expireTest(long clock){if(testTarget>0&&clock>=testUntil){testTarget=0;testUntil=0;testIssued=false;testRevision++;epoch();}}
    private synchronized String testStatus(){
        long clock=System.nanoTime()/1000000L;expireTest(clock);
        return "{\"sessionId\":\""+testId+"\",\"revision\":"+testRevision+",\"minimumKbps\":"+minimum+",\"maximumKbps\":"+maximum+
            ",\"observedKbps\":"+testCurrent+",\"overrideKbps\":"+testTarget+",\"remainingMs\":"+Math.max(0,testUntil-clock)+
            ",\"eligible\":"+(testEligible&&clock-testSeen<=10000)+",\"issued\":"+testIssued+",\"inPlace\":"+inPlace+
            ",\"reason\":\""+reason+"\",\"attempts\":"+attempts+",\"handoffFailures\":"+handoffFailures+",\"handoffPending\":"+(pendingTarget>0)+",\"reportAgeMs\":"+Math.max(0,clock-testSeen)+"}";
    }
    public static String testSessions(){
        java.util.List<BufferAdaptiveController> list;
        synchronized(TESTS){list=new java.util.ArrayList<BufferAdaptiveController>(TESTS.keySet());}
        StringBuilder out=new StringBuilder("[");
        for(BufferAdaptiveController p:list){if(out.length()>1)out.append(',');out.append(p.testStatus());}return out.append(']').toString();
    }
    /** Exact handle + compare-and-set revision; target zero clears. Leases
     * auto-clear even if a test runner disconnects. Advice is sent ONCE through
     * the existing client rate/frame-ACK path, never by creating a producer. */
    public static String testOverride(String id,long expected,int target,int seconds){
        if(id==null||!id.matches("[0-9a-f]{32}")||expected<0||target<0||seconds<0||seconds>300||target>0&&seconds<15||target==0&&seconds!=0)
            throw new IllegalArgumentException("invalid_test_override");
        BufferAdaptiveController selected=null;
        synchronized(TESTS){for(java.util.Map.Entry<BufferAdaptiveController,String> e:TESTS.entrySet())if(id.equals(e.getValue()))selected=e.getKey();}
        if(selected==null)throw new IllegalStateException("test_session_unavailable");
        synchronized(selected){
            long clock=System.nanoTime()/1000000L;selected.expireTest(clock);
            if(expected!=selected.testRevision)throw new IllegalStateException("test_revision_changed");
            if(target>0&&(target<selected.minimum||target>selected.maximum))throw new IllegalArgumentException("test_target_outside_session_range");
            if(target>0&&(!selected.testEligible||clock-selected.testSeen>10000))throw new IllegalStateException("test_session_ineligible");
            if(target>0&&!selected.inPlace&&(selected.testAttempts>=2||selected.pendingTarget>0))throw new IllegalStateException("test_handoff_budget");
            selected.testTarget=target;selected.testUntil=target==0?0:clock+seconds*1000L;selected.testIssued=false;selected.testRevision++;selected.epoch();
            return selected.testStatus();
        }
    }
}
