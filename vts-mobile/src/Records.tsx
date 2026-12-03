import React, { useState } from 'react'
import { View } from 'react-native'
import { api, Row } from './api'
import { Btn, Card, Label, s, useLoad } from './ui'

export function Records({
    path,
    params = {},
    revision = 0,
    render,
    interval = 0,
}: {
    path: string
    params?: Row
    revision?: number
    interval?: number
    render: (row: Row) => React.ReactNode
}) {
    const [page, setPage] = useState(1)
    const result = useLoad<Row>(
        () => api.get(path, { ...params, current: page, size: 20 }),
        JSON.stringify([path, params, page, revision]),
        interval
    )
    const rows: Row[] = result.data?.records || []
    return (
        <>
            {result.status}
            {!result.status && !rows.length && <Label>暂无记录</Label>}
            {rows.map((row, i) => (
                <Card key={String(row.id ?? row.seq ?? i)}>{render(row)}</Card>
            ))}
            <View style={s.row}>
                <Btn title="上一页" disabled={page === 1} onPress={() => setPage((p) => p - 1)} />
                <Label>{String(page)}</Label>
                <Btn
                    title="下一页"
                    disabled={
                        result.data?.total != null ? page * 20 >= Number(result.data.total) : rows.length < 20
                    }
                    onPress={() => setPage((p) => p + 1)}
                />
                <Btn title="刷新" onPress={result.reload} />
            </View>
        </>
    )
}
