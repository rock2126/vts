import Iconfont from '@/components/Base/Iconfont'
import { useCondition } from '@/hooks/app/useCondition'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { formatNum } from '@/utils'
import { cn } from '@/utils/cn'

export default function ConditionItems({ size = 'pc' }: { size?: 'pc' | 'mobile' }) {
  const i18n = useI18n()

  const { conditions } = useCondition()

  return (
    <>
      {conditions.map((condition) => (
        <div key={condition.label} className="flex flex-col items-start gap-[3px]">
          <span className={cn(' text-white text-xs')}>{condition.label}</span>
          <div className={cn('flex flex-row items-center gap-0.5 text-white text-sm')}>
            <span className="">{formatNum(condition.value)}</span>
            <span className="text-weak">&nbsp;/&nbsp;</span>
            <span className="text-weak">{formatNum(condition.max)}</span>
            <span className="text-weak">{condition.unit}</span>
            {condition.done ? (
              <span className="ml-0.5">
                &nbsp;
                <Iconfont name="wancheng" color="white" size={20} />
              </span>
            ) : null}
          </div>
        </div>
      ))}
    </>
  )
}
