package org.opensagetv.vibe.ffmpeg;

/** Virtual receipt-clock tests of the real shared production policy. These
 * prove decisions, not real network throughput or decoded presentation. */
public final class BufferAdaptiveRampTest {
    private static void eq(long expected,long actual){if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        ramp(false);ramp(true);unconfirmedFailures();successfulChangeResetsFailures();unknownAndPausedDoNotFail();pressureAfterSuccessfulChanges();staleAndSuperseded();
        System.out.println("PASS full healthy8000 ramp, confirmation/epoch/pause/gap/one-pending/failure-budget/reset/pressure guards");
    }
    private static void ramp(boolean inPlace){
        BufferAdaptiveController policy=new BufferAdaptiveController(250,8000,inPlace);
        int current=BufferAdaptiveController.startupBitrate(250,8000),changes=0;
        int[] expected={2500,3100,3850,4800,6000,7500,8000};
        for(int i=0;i<300;i++){
            int advice=policy.observe(i*3000L,i+1,30000,false,true,true,current);
            if(advice>0){eq(expected[changes++],advice);current=advice;policy.epoch();}
        }
        eq(8000,current);eq(7,changes);
    }
    private static final class Run {
        final BufferAdaptiveController policy=new BufferAdaptiveController(250,8000,false);
        long now,report;int current=2000;
        int tick(boolean buffering,boolean eligible,boolean ready){
            int advice=policy.observe(now,++report,buffering?0:30000,buffering,eligible,ready,current);
            now+=3000;return advice;
        }
        int advise(){for(int i=0;i<100;i++){int advice=tick(false,true,true);if(advice>0)return advice;}throw new AssertionError("advice missing");}
        void confirm(int target){current=target;policy.epoch();eq(0,tick(false,true,true));}
        void awaitFailure(){for(int i=0;i<30;i++){
            eq(0,tick(false,true,true));
            if(policy.json(report,0).contains("\"reason\":\"handoff-unconfirmed\""))return;
        }throw new AssertionError("unconfirmed attempt did not expire");}
    }
    private static void unconfirmedFailures(){
        Run r=new Run();eq(2500,r.advise());
        // Repeated old-rate feedback cannot create overlapping advice. Two
        // unconfirmed results remain bounded even after observation epochs.
        r.policy.epoch();r.awaitFailure();eq(2500,r.advise());r.awaitFailure();
        for(int i=0;i<100;i++)eq(0,r.tick(false,true,true));
        if(!r.policy.json(r.report,0).contains("handoff-failure-budget"))throw new AssertionError("failure budget missing");
    }
    private static void successfulChangeResetsFailures(){
        Run r=new Run();eq(2500,r.advise());r.awaitFailure();
        int next=r.advise();r.confirm(next);
        if(!r.policy.json(r.report,0).contains("\"handoffFailures\":0"))throw new AssertionError("success retained failure");
        // More than two total changes remain legal after real confirmation.
        for(int i=0;i<4;i++){next=r.advise();r.confirm(next);}
        if(r.current<=3100)throw new AssertionError("successful ramp capped");
    }
    private static void unknownAndPausedDoNotFail(){
        Run r=new Run();int target=r.advise();
        for(int i=0;i<50;i++)eq(0,r.tick(false,false,true));
        for(int i=0;i<50;i++)eq(0,r.tick(false,true,false));
        r.now+=120000;eq(0,r.tick(false,true,true));
        if(!r.policy.json(r.report,0).contains("\"handoffFailures\":0"))throw new AssertionError("pause/gap counted as failed output");
        r.confirm(target);
        if(r.policy.json(r.report,0).contains("\"handoffPending\":true"))throw new AssertionError("pending confirmation not retired");
    }
    private static void pressureAfterSuccessfulChanges(){
        Run r=new Run();r.confirm(r.advise());r.confirm(r.advise());
        int before=r.current,down=0;
        for(int i=0;i<50;i++){down=r.tick(true,true,true);if(down>0)break;}
        if(down<250||down>=before)throw new AssertionError("successful changes blocked later downshift");
        r.confirm(down);
        if(r.advise()<=down)throw new AssertionError("healthy ramp cannot resume after pressure");
    }
    private static void staleAndSuperseded(){
        Run r=new Run();int target=r.advise();
        eq(0,r.policy.observe(r.now,r.report,30000,false,true,true,target));
        if(!r.policy.json(r.report,0).contains("\"handoffPending\":true"))throw new AssertionError("Duplicate report confirmed target");
        r.current=1900;eq(0,r.tick(false,true,true));
        String state=r.policy.json(r.report,0);
        if(!state.contains("handoff-superseded")||!state.contains("\"handoffFailures\":0")||state.contains("\"handoffPending\":true"))
            throw new AssertionError("Independent rate did not supersede pending without failure");
    }
}
