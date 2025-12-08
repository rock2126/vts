import { useEnv } from '@/context/envProvider'
import { useLang } from '@/context/languageProvider'

export default function BannerComp() {
  const { isMobile, breakPoint } = useEnv()
  const { lng } = useLang()
  const isZh = lng === 'zh-TW'

  // useLangChange(() => {
  //   queryBanner?.({ BannerType: 4 })
  // }, [])

  // if (bannerLoading) {
  //   return <Skeleton paragraph={{ rows: 3 }} active title={false} />
  // }

  const getDefaultBanner = () => {
    let imgUrl: any = ''
    if (isMobile) {
      imgUrl = {
        'en-US': '/img/default-banner/home-banner-en-mobile.png',
        'zh-TW': '/img/default-banner/home-banner-zh-mobile.png',
        'zh-CN': '/img/default-banner/home-banner-zh-mobile.png',
        'id-ID': '/img/default-banner/home-banner-id-mobile.png',
        'vi-VN': '/img/default-banner/home-banner-en-mobile.png',
        'th-TH': '/img/default-banner/home-banner-en-mobile.png'
      }[lng]
    } else {
      imgUrl = {
        'en-US': '/img/default-banner/home-banner-en.png',
        'zh-TW': '/img/default-banner/home-banner-zh.png',
        'zh-CN': '/img/default-banner/home-banner-zh.png',
        'id-ID': '/img/default-banner/home-banner-id.png',
        'vi-VN': '/img/default-banner/home-banner-en.png',
        'th-TH': '/img/default-banner/home-banner-en.png'
      }[lng]
    }
    return imgUrl
  }

  return (
    // <Carousel autoplay={true}>
    //   {bannerList?.map((v, index) => (
    //     <div
    //       key={index}
    //       onClick={() => {
    //         window.open(formatUrl(v.bannerUrl))
    //       }}
    //       className="cursor-pointer relative"
    //     >
    //       {/* 不能使用banner的图片，会变形拉伸，先固定一个图片 */}
    //       <img src={'/img/banner.png' || v.bannerImage} className="w-full h-full" style={{ height: 90 }} />
    //       <div className="flex justify-between items-center px-4 absolute top-[30%] w-full">
    //         <span
    //           className={classNames('font-bold text-main', {
    //             'text-sm': isMobile,
    //             'text-base': !isMobile
    //           })}
    //         >
    //           {v.bannerName}
    //         </span>
    //         <img src={'/img/icons/arrow-full-icon.png' || v.bannerImage} className="w-[32px] h-[32px]" />
    //       </div>
    //     </div>
    //   ))}
    // </Carousel>
    <>
      <img src={getDefaultBanner()} className="w-full h-full" style={{ height: 90 }} />
    </>
  )
}
