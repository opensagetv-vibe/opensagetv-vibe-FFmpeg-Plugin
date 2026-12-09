package org.opensagetv.vibe.ffmpeg;

import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

public final class OwnedTsBufferTest {
    static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception {
        OwnedTsBuffer b=new OwnedTsBuffer(188*2);byte[] source=new byte[188*5];
        for(int i=0;i<source.length;i++)source[i]=(byte)(i%251);
        AtomicReference<Throwable> failure=new AtomicReference<Throwable>();
        Thread producer=new Thread(()->{try{b.append(source,0,source.length);b.finish();}catch(Throwable e){failure.set(e);}});
        producer.start();long deadline=System.nanoTime()+2_000_000_000L;
        while(b.size()<376&&System.nanoTime()<deadline)Thread.sleep(1);
        check(b.size()==376&&producer.isAlive(),"Bounded producer must backpressure before a reader");
        OwnedTsBuffer.Reader reader=b.open(0);byte[] actual=new byte[source.length];int n=reader.read(actual,0,188);
        check(n==188,"initial read");reader.close();
        // Retake exactly the consumed offset; do not replay already returned bytes.
        reader=b.open(188);int at=188;
        while((n=reader.read(actual,at,actual.length-at))>0){at+=n;if(at==actual.length)break;}
        producer.join(2000);check(!producer.isAlive()&&failure.get()==null,"Producer completion");
        check(Arrays.equals(source,actual),"Exact bytes across connection replacement");
        check(reader.read(new byte[1],0,1)==-1,"Honest EOF");
        try{b.open(0);throw new AssertionError("Retired offset accepted");}catch(IOException expected){}
        OwnedTsBuffer.Reader next=b.open(source.length);
        try{reader.read(new byte[1],0,1);throw new AssertionError("Old lease survived takeover");}catch(IOException expected){}
        b.close();try{next.read(new byte[1],0,1);throw new AssertionError("Closed owner still read");}catch(IOException expected){}
        OwnedTsBuffer blocked=new OwnedTsBuffer(188);Thread waiter=new Thread(()->{try{blocked.append(new byte[376],0,376);}catch(IOException expected){}});
        waiter.start();Thread.sleep(20);blocked.close();waiter.join(2000);check(!waiter.isAlive(),"Stop must release producer backpressure");
        OwnedTsBuffer failed=new OwnedTsBuffer(188);failed.append(new byte[188],0,188);failed.fail();
        check(!failed.finished(),"Failed producer reported normal completion");
        try(OwnedTsBuffer.Reader failureReader=failed.open(0)){
            check(failureReader.read(new byte[188],0,188)==188,"Already-produced bytes were lost");
            try{failureReader.read(new byte[1],0,1);throw new AssertionError("Producer failure hidden as normal EOF");}catch(IOException expected){}
        }
        System.out.println("PASS bounded TS backpressure, exact-offset takeover, retired leases, EOF and Stop");
    }
}
