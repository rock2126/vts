import { useIntl } from '@umijs/max'

import PageContainer from '@/components/Admin/PageContainer'

import List from './list'

export default function withdrawalRecord() {
  const intl = useIntl()

  return (
    <PageContainer pageBgColorMode="gray" contentStyle={{ paddingTop: 15, paddingInline: 36 }}>
      <List />
    </PageContainer>
  )
}
