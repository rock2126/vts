import { Text } from '@/pages/webapp/components/Base/Text'

export const StatisticItem = ({
  label,
  value,
  unit = '$',
  position = 'left'
}: {
  label: string
  value: string
  unit?: string
  position?: 'left' | 'right'
}) => {
  return (
    <div className="flex flex-col">
      {position === 'left' ? (
        <div className="flex flex-row items-center">
          <span className="text-[20px] leading-[28px] font-medium"> {unit}</span>&nbsp;
          <span className="text-[20px] leading-[28px] font-dingpro-medium">{value}</span>
        </div>
      ) : (
        <div className="flex flex-row items-center">
          <span className="text-[20px] leading-[28px] font-dingpro-medium">{value}</span>&nbsp;
          <span className="text-[20px] leading-[28px] font-medium"> {unit}</span>
        </div>
      )}
      <Text color="weak" size="sm">
        {label}
      </Text>
    </div>
  )
}
