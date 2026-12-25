import { CopyOutlined } from '@ant-design/icons'
import { useIntl } from '@umijs/max'
import { Typography } from 'antd'

import { message } from '@/utils/message'

type IProps = {
  children: any
  style?: React.CSSProperties
  textStyle?: React.CSSProperties
}

export default function CopyComp({ children, style, textStyle }: IProps) {
  const intl = useIntl()
  return (
    <Typography.Paragraph
      style={{ marginBottom: 0, display: 'flex', alignItems: 'baseline', ...style }}
      copyable={{
        // icon: <img src="/img/icons/copy@2x.png" className="w-[18px] h-[18px] relative top-[3px]" />,
        icon: <CopyOutlined style={{ fontSize: 14, color: '#9E9E9E' }} />,
        onCopy: (event: any) => {
          message.success(intl.formatMessage({ id: 'common.fuzhichenggong' }))
        },
        text: children
      }}
    >
      <span className="truncate inline-block" style={{ ...textStyle }}>
        {children}
      </span>
    </Typography.Paragraph>
  )
}
