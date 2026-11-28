package com.tradexai.live;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
final class TickParser {
    static final class Tick { final long token; final double price; Tick(long t,double p){token=t;price=p;} }
    // Kite binary mode=ltp packets: uint16 count; uint16 size; uint32 token; int32 price.
    static List<Tick> parse(byte[] bytes){
        List<Tick> result=new ArrayList<>();
        if(bytes==null || bytes.length<2)return result; // heartbeat
        ByteBuffer b=ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        int count=(b.getShort()&0xffff);
        for(int i=0;i<count;i++){
            if(b.remaining()<2)return new ArrayList<>();
            int len=(b.getShort()&0xffff);
            if(len<8||len>b.remaining())return new ArrayList<>();
            int end=b.position()+len;
            long token=(b.getInt()&0xffffffffL); int raw=b.getInt();
            int segment=(int)(token&255);
            double divisor=segment==3?10000000.0:segment==6?10000.0:100.0;
            if(raw>=0)result.add(new Tick(token,raw/divisor));
            b.position(end);
        }
        return result;
    }
}
