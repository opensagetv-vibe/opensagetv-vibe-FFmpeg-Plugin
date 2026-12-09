package org.opensagetv.vibe.ffmpeg;

import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** One positive snapshot per runtime-owner identity, not a timer.
 * Serializes the cold query; failures retain only a1s anti-storm backoff.
 * Unknown/changed identities never inherit an old positive result. */
final class CapabilitySnapshotCache {
    private final Supplier<String> identity;
    private final Supplier<MimRuntime.Snapshot> query;
    private final LongSupplier clock;
    private MimRuntime.Snapshot value=MimRuntime.Snapshot.empty();
    private String key;
    private long failureAt;
    CapabilitySnapshotCache(Supplier<String> identity,Supplier<MimRuntime.Snapshot> query,LongSupplier clock){this.identity=identity;this.query=query;this.clock=clock;}
    synchronized MimRuntime.Snapshot get(boolean force){
        String before=identity.get();long now=clock.getAsLong();
        if(!force&&before!=null&&before.equals(key)){
            if(positive(value))return value;
            if(now>=failureAt&&now-failureAt<1000L)return value;
        }
        MimRuntime.Snapshot next=query.get();
        if(next.ok()&&!positive(next))next=MimRuntime.Snapshot.error(now,"invalid capability snapshot");
        String after=identity.get();
        value=next;key=before!=null&&before.equals(after)?after:null;failureAt=now;
        return next;
    }
    private static boolean positive(MimRuntime.Snapshot snapshot){
        // Preserve older runtimes' sparse capability objects; each consumer
        // still validates its own exact revision. Only parsed nonempty objects
        // without an error are cacheable, never arbitrary text or an empty map.
        return snapshot.ok()&&snapshot.raw.trim().startsWith("{")
                &&!snapshot.json.isEmpty()&&!snapshot.json.containsKey("error");
    }
}
