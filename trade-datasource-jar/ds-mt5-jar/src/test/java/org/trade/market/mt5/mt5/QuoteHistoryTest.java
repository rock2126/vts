package org.trade.market.mt5.mt5;

import org.junit.jupiter.api.Test;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class QuoteHistoryTest {
    @Test void decodesFullWidthOpeningPriceAndChecksCompleteResponse() {
        var bits = new Bits();
        bits.record(0,false);bits.record(0,false);bits.record(0,false);
        bits.record(3_000_000_000L,true);bits.record(100,false);bits.record(100,false);bits.record(20,true);bits.record(1,false);
        byte[] response = response(bits,1);
        var bars = new QuoteHistory(null).ParseSelect(new InBuf(response,0),"EURUSD");
        assertEquals(1,bars.size());assertEquals(30_000_000d,bars.get(0).OpenPrice);
        assertEquals(30_000_000.2d,bars.get(0).ClosePrice);
        byte[] trailing=Arrays.copyOf(response,response.length+1);
        assertThrows(IllegalArgumentException.class,()->new QuoteHistory(null).ParseSelect(new InBuf(trailing,0),"EURUSD"));
        assertThrows(RuntimeException.class,()->new QuoteHistory(null).ParseSelect(new InBuf(response(bits,2),0),"EURUSD"));
    }
    @Test void successfulEmptyAndNonzeroStatusAreDistinct() {
        assertTrue(new QuoteHistory(null).ParseSelect(new InBuf(new byte[6],0),"EURUSD").isEmpty());
        byte[] failure=ByteBuffer.allocate(6).order(ByteOrder.LITTLE_ENDIAN).putInt(99999).array();
        assertThrows(IllegalStateException.class,()->new QuoteHistory(null).ParseSelect(new InBuf(failure,0),"EURUSD"));
    }
    @Test void rejectsCompressedTruncatedAndWrongSymbolContainers() {
        var bits=new Bits(); byte[] data=response(bits,0);
        assertThrows(IllegalArgumentException.class,()->new QuoteHistory(null).ParseSelect(new InBuf(data,0),"OTHER"));
        byte[] compressed=data.clone();compressed[6+95]=1;
        assertThrows(RuntimeException.class,()->new QuoteHistory(null).ParseSelect(new InBuf(compressed,0),"EURUSD"));
        assertThrows(RuntimeException.class,()->new QuoteHistory(null).ParseSelect(new InBuf(Arrays.copyOf(data,data.length-1),0),"EURUSD"));
    }
    @Test void extendedFieldsAreActuallySkippedAndOversizedPrefixesFail() {
        var bits=new Bits();bits.record(42,false);bits.record(7,false);
        HistHeader h=new HistHeader();h.AlignBit=2;h.BitSize=bits.size();
        var reader=new BitReader(bits.bytes(),h);reader.SkipRecords(8,4);
        assertEquals(7,reader.GetLong());
        byte[] huge=new byte[100];Arrays.fill(huge,(byte)255);h.BitSize=800;
        assertThrows(IllegalArgumentException.class,()->new BitReader(huge,h).GetRecord(8));
    }
    private static byte[] response(Bits bits,int count) {
        byte[] data=bits.bytes();
        ByteBuffer b=ByteBuffer.allocate(6+129+data.length).order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(0).putShort((short)1);int start=b.position();
        b.putShort((short)129);b.put("EURUSD".getBytes(StandardCharsets.UTF_16LE));
        b.position(start+72);b.putInt(data.length).putInt(data.length).putInt(bits.size()).putInt(count);
        b.put((byte)2).putInt(0).putShort((short)2).putShort((short)0).putInt(1);
        b.position(start+129);b.put(data);return b.array();
    }
    private static class Bits {
        List<Integer> bits=new ArrayList<>();
        void value(long n,int width) {for(int i=0;i<width;i++)bits.add((int)(n>>>i & 1));}
        void record(long n,boolean signed) {
            int width=n==0?0:64-Long.numberOfLeadingZeros(Math.abs(n));
            int pairs=(width+1)/2;int remaining=pairs;
            while(remaining>=3){value(3,2);remaining-=3;}value(remaining,2);
            if(signed)value(n<0?1:0,1);value(Math.abs(n),pairs*2);
        }
        int size(){return bits.size();}
        byte[] bytes(){byte[] b=new byte[(size()+7)/8];for(int i=0;i<size();i++)b[i/8]|=(byte)(bits.get(i)<<(i%8));return b;}
    }
}
