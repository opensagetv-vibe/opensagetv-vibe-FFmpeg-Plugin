package org.opensagetv.vibe.ffmpeg;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
public final class CapabilitySnapshotCacheTest {
    static void check(boolean value,String reason){if(!value)throw new AssertionError(reason);}
    static MimRuntime.Snapshot good(){Map<String,Object> map=new HashMap<>();map.put("mimVersion","0.4.22");map.put("platform","linux-x64");return new MimRuntime.Snapshot(0,"{}",map,null);}
    public static void main(String[] args)throws Exception{
        AtomicLong clock=new AtomicLong(10000);AtomicInteger queries=new AtomicInteger();AtomicReference<String> identity=new AtomicReference<>("first");
        CapabilitySnapshotCache cache=new CapabilitySnapshotCache(identity::get,()->{queries.incrementAndGet();return good();},clock::get);
        cache.get(false);clock.addAndGet(86400000L);cache.get(false);check(queries.get()==1,"positive capabilities expired by age");
        cache.get(true);check(queries.get()==2,"explicit refresh ignored");identity.set("ini/tool/marker changed");cache.get(false);check(queries.get()==3,"identity failed to invalidate");
        identity.set(null);cache.get(false);cache.get(false);check(queries.get()==5,"unknown identity reused positive state");
        AtomicInteger failures=new AtomicInteger();CapabilitySnapshotCache errors=new CapabilitySnapshotCache(()->"stable",()->{failures.incrementAndGet();return MimRuntime.Snapshot.error(clock.get(),"unavailable");},clock::get);
        errors.get(false);errors.get(false);check(failures.get()==1,"failure query storm");clock.addAndGet(1001);errors.get(false);check(failures.get()==2,"failure never retried");errors.get(true);check(failures.get()==3,"forced failure refresh ignored");
        CapabilitySnapshotCache malformed=new CapabilitySnapshotCache(()->"stable",()->new MimRuntime.Snapshot(0,"garbage",Collections.emptyMap(),null),clock::get);check(!malformed.get(false).ok(),"malformed snapshot cached as positive");
        AtomicInteger concurrent=new AtomicInteger();CapabilitySnapshotCache shared=new CapabilitySnapshotCache(()->"stable",()->{concurrent.incrementAndGet();try{Thread.sleep(40);}catch(InterruptedException e){Thread.currentThread().interrupt();}return good();},clock::get);
        ExecutorService pool=Executors.newFixedThreadPool(8);List<Future<?>> requests=new ArrayList<>();try{for(int i=0;i<8;i++)requests.add(pool.submit(()->check(shared.get(false).ok(),"query failed")));for(Future<?> request:requests)request.get(2,TimeUnit.SECONDS);}finally{pool.shutdownNow();}check(concurrent.get()==1,"duplicate concurrent cold probes");
        AtomicInteger mutations=new AtomicInteger();AtomicReference<String> stamp=new AtomicReference<>("before");CapabilitySnapshotCache changedDuring=new CapabilitySnapshotCache(stamp::get,()->{mutations.incrementAndGet();stamp.set("after");return good();},clock::get);changedDuring.get(false);changedDuring.get(false);check(mutations.get()==2,"identity changed during query was cached");
        System.out.println("CapabilitySnapshotCacheTest PASS: age, force, identity, unknown, failure/backoff, malformed, concurrent, in-flight change");
    }
}
