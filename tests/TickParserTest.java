package com.tradexai.live;
import java.nio.ByteBuffer;
public class TickParserTest {
 public static void main(String[] a){
  byte[] p=ByteBuffer.allocate(22).putShort((short)2).putShort((short)8).putInt(256265).putInt(2450010).putShort((short)8).putInt(259).putInt(835000000).array();
  var ticks=TickParser.parse(p);
  if(ticks.size()!=2||ticks.get(0).token!=256265||Math.abs(ticks.get(0).price-24500.10)>0.001||Math.abs(ticks.get(1).price-83.5)>0.001)throw new AssertionError();
  if(!TickParser.parse(new byte[]{0}).isEmpty()||!TickParser.parse(java.util.Arrays.copyOf(p,21)).isEmpty())throw new AssertionError();
  System.out.println("Tick parser: valid, multi-packet, currency scaling, heartbeat and truncated input passed");
 }
}
