import Balance from '@/components/App/Balance'
import Commissions from '@/components/App/Commissions'
import Level from '@/components/App/Level'
import Rebates from '@/components/App/Rebates'
import React from 'react'

const Page: React.FC = () => {
  return (
    <div className="flex flex-row gap-5 xl:h-[834px] xl:w-[1400px] xxl:w-[1540px] xxl:h-[920px] mx-auto">
      <div className=" flex flex-col gap-5 xl:w-[965px] xxl:w-[1062px]">
        <div className=" flex flex-row gap-5 xl:h-[272px] xxl:h-[300px] justify-between">
          <Balance />
          <Rebates />
        </div>
        <Commissions />
      </div>
      <Level />
    </div>

    // <ProCard
    //   style={{
    //     width: '100%',
    //     height: '100%',
    //     marginTop: 4,
    //     marginLeft: 'auto',
    //     marginRight: 'auto',
    //     overflow: 'hidden'
    //   }}
    //   layout="center"
    //   ghost
    //   direction="row"
    //   gutter={18}
    //   headStyle={{ paddingTop: 0 }}
    // >
    //   <ProCard colSpan={{ xs: 16, sm: 16 }} ghost direction="column">
    //     <ProCard ghost colSpan={{ xs: 24, sm: 24 }} gutter={[9, 0]} direction="row">
    //       <ProCard ghost colSpan={{ xs: 12, sm: 12 }} style={{ marginLeft: -4.5, height: 272 }}>
    //         <Balance />
    //       </ProCard>
    //       <ProCard ghost colSpan={{ xs: 12, sm: 12 }} style={{ backgroundColor: 'green', marginLeft: 4.5, height: 272 }}>
    //         <Rebates />
    //       </ProCard>
    //     </ProCard>
    //     <ProCard ghost colSpan={{ xs: 24, sm: 24 }} style={{ backgroundColor: 'yellow', marginTop: 18 }}>
    //       <Commissions />
    //     </ProCard>
    //   </ProCard>
    //   <ProCard ghost colSpan={{ xs: 8, sm: 8 }} style={{ backgroundColor: 'red', height: 834 }}>
    //     <Level />
    //   </ProCard>
    // </ProCard>
  )
}
export default Page
