import { List } from 'antd'

export default function Notice() {
  return (
    <List
      size="small"
      dataSource={Array.from({ length: 20 }, (k, v) => v)}
      split={false}
      renderItem={(item: any) => (
        <List.Item>
          <div className="flex justify-start items-center">
            <div className="border border-main p-2 rounded-md w-[34px] h-[34px]">
              <img src="/img/icons/gg@2x.png" className="w-full h-full" />
            </div>
            <div className="flex flex-col ml-4">
              <div className="text-main truncate">晚间CP势必反弹，留间晚间晚间晚间晚间晚P晚间CP势必反弹，留间晚间晚间晚间晚间晚P</div>
              <span className="ml16 text-sub">2023-08-16</span>
            </div>
          </div>
        </List.Item>
      )}
      style={{
        overflowY: 'auto',
        height: '100%',
        paddingBottom: 70
      }}
    />
  )
}
