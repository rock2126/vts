package org.trade.market.history;
import org.junit.jupiter.api.Test;
import org.trade.market.mapper.KlineHistoryMapper;
import org.trade.market.service.impl.KlineWriter;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class Mt5HistoryRepairTest {
    @Test void fixedWindowsAdvanceAcrossSparseOrEmptyBarsAndDirectionsAreIndependent() throws Exception {
        var properties=new Mt5HistoryProperties();properties.setWindowMinutes(5);
        var route=Mt5HistorySourceTest.route();
        var source=mock(Mt5HistorySource.class);var mapper=mock(KlineHistoryMapper.class);var writer=mock(KlineWriter.class);
        var progress=new HistoryProgress(); progress.setStartTime(route.start());progress.setSourceIdentity("id");
        progress.setAnchor(route.start()+600000);progress.setBackwardCursor(progress.getAnchor());progress.setForwardCursor(progress.getAnchor());
        when(mapper.progress("TEST")).thenReturn(progress);
        when(source.fetch(eq(route),eq(progress.getAnchor()),eq(progress.getAnchor()+300000),anyInt()))
            .thenThrow(new java.util.concurrent.TimeoutException());
        var empty=new Mt5HistorySource.Result(progress.getAnchor()-300000,progress.getAnchor(),"id",List.of());
        when(source.fetch(eq(route),eq(empty.from()),eq(empty.to()),anyInt())).thenReturn(empty);
        var job=new Mt5HistoryRepair(properties,source,mapper,writer);
        job.runDirection(route,"id",true,progress.getAnchor()+900000);
        job.runDirection(route,"id",false,progress.getAnchor()+900000);
        verify(writer,times(1)).writeHistory(route,empty,false);
        verify(mapper,never()).advance(anyString(),anyString(),anyBoolean(),anyLong(),anyLong());
    }
    @Test void changedSourceCannotReuseExistingProgress() throws Exception {
        var source=mock(Mt5HistorySource.class);var mapper=mock(KlineHistoryMapper.class);var writer=mock(KlineWriter.class);
        var progress=new HistoryProgress();progress.setSourceIdentity("old");
        when(mapper.progress("TEST")).thenReturn(progress);
        new Mt5HistoryRepair(new Mt5HistoryProperties(),source,mapper,writer)
            .runDirection(Mt5HistorySourceTest.route(),"new",true,1000000);
        verifyNoInteractions(source,writer);
    }
    @Test void serverStatusErrorBacksOffWithoutAdvancingProgress() throws Exception {
        var properties=new Mt5HistoryProperties();properties.setWindowMinutes(5);
        var route=Mt5HistorySourceTest.route();
        var source=mock(Mt5HistorySource.class);var mapper=mock(KlineHistoryMapper.class);var writer=mock(KlineWriter.class);
        var progress=new HistoryProgress();progress.setStartTime(route.start());progress.setSourceIdentity("id");
        progress.setAnchor(route.start()+600000);progress.setBackwardCursor(progress.getAnchor());progress.setForwardCursor(progress.getAnchor());
        when(mapper.progress("TEST")).thenReturn(progress);
        when(source.fetch(eq(route),eq(progress.getAnchor()),eq(progress.getAnchor()+300000),anyInt()))
            .thenThrow(new IllegalStateException("HISTORY_SERVER_STATUS_1"));
        var job=new Mt5HistoryRepair(properties,source,mapper,writer);
        job.runDirection(route,"id",true,progress.getAnchor()+900000);
        job.runDirection(route,"id",true,progress.getAnchor()+900000);
        verify(source,times(1)).fetch(eq(route),eq(progress.getAnchor()),eq(progress.getAnchor()+300000),anyInt());
        verifyNoInteractions(writer);
        verify(mapper,never()).advance(anyString(),anyString(),anyBoolean(),anyLong(),anyLong());
    }
}
