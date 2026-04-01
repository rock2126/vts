import { shadeColor } from '@/utils/color'

import { bgColorBase, colorBrandPrimary, colorTextPrimary, fontFamily, gray } from './theme.config'

const gray150 = gray['150']
const gray500 = gray['500']
const gray600 = gray['600']
const gray900 = gray['900']

// antd的主题色
const colorPrimary = colorBrandPrimary //  antd的主题色设置为黑色，页面中大部分组件使用到黑色，避免修改太多

// antd5 token主题配置
export default {
  // 全局token
  colorPrimary, // 主要颜色，影响最大，同步修改config/defaultSettings中的配置
  colorPrimaryHover: gray['500'], // 主色梯度下的悬浮态
  colorPrimaryBorderHover: gray['500'],
  colorPrimaryBgHover: 'rgba(0, 0, 0, 0.04)',
  colorPrimaryBg: bgColorBase,
  colorBorder: gray['150'], // 默认使用的边框颜色, 用于分割不同的元素，例如：表单的分割线、卡片的分割线等。
  fontSize: 14, // 默认14
  borderRadius: 7, // 圆角
  colorBgContainerDisabled: bgColorBase, // 禁用背景颜色
  fontFamily, // 字体
  colorText: colorTextPrimary, // 文字主色
  motion: false, // 动画关闭，否则切换主题样式会闪烁
  Layout: {
    colorBgHeader: gray['bg']
  },
  // 组件对应的token
  Tabs: {
    itemHoverColor: gray900, // 标签悬浮态文本颜色
    itemActiveColor: gray900, // 标签激活态文本颜色
    itemSelectedColor: gray900,
    itemColor: gray500,
    inkBarColor: gray900, // 指示条颜色
    titleFontSize: 16
  },
  Button: {
    colorPrimary: colorBrandPrimary,
    colorPrimaryHover: shadeColor(colorBrandPrimary, 60), // 主色梯度下的悬浮态
    colorPrimaryBorderHover: shadeColor(colorBrandPrimary, 60), // 主色梯度下的悬浮态
    colorPrimaryActive: colorBrandPrimary, // 主色梯度下的深色激活态。
    defaultBorderColor: gray150
    // borderColorDisabled // 禁用状态边框颜色
    // https://ant-design.antgroup.com/components/button-cn#%E4%B8%BB%E9%A2%98%E5%8F%98%E9%87%8Fdesign-token
  },
  Select: {
    multipleItemBg: 'rgba(24, 62, 252, 0.04)',
    optionActiveBg: '#fafafa',
    optionSelectedBg: '#fafafa' // 选项选中时背景色
  },
  InputNumber: {
    activeBorderColor: gray500, // 激活态边框色
    handleHoverColor: gray500, // 操作按钮悬浮颜色
    hoverBorderColor: gray500, // 悬浮态边框色
    activeShadow: 'none' // 激活态阴影
  },
  Input: {
    activeBorderColor: gray500, // 激活态边框色
    hoverBorderColor: gray500, // 悬浮态边框色
    activeShadow: 'none' // 激活态阴影
  },
  DatePicker: {
    // activeBorderColor: gray500, // 激活态边框色
    // cellRangeBorderColor: gray500, // 选取范围时单元格边框色
    // hoverBorderColor: gray500, // 悬浮态边框色
    // cellHoverWithRangeBg: gray500 // 选取范围内的单元格悬浮态背景色
  },
  Form: {
    itemMarginBottom: 0 // 表单项底部间距
  },
  Table: {
    // rowHoverBg: 'rgba(24,62,252,0.05)'
    // headerBg: 'white',
    headerColor: '#6A7073',
    headerSplitColor: 'white'
  },
  Message: {
    contentBg: 'rgba(1,1,1,0.6)'
  },
  Dropdown: {
    zIndexPopup: 1020 // 下拉菜单 z-index
  },
  Slider: {
    dotActiveBorderColor: colorBrandPrimary,
    handleActiveColor: colorBrandPrimary,
    handleColor: colorBrandPrimary
  },
  Carousel: {
    dotHeight: 0,
    dotWidth: 0
  },
  Radio: {
    buttonColor: 'red'
  },
  Segmented: {
    itemSelectedBg: 'rgb(247, 247, 247)',
    itemSelectedColor: '#222222',
    boxShadowTertiary: 'none',
    trackPadding: 5,
    itemColor: gray['110'],
    trackBg: 'rgba(255, 255, 255, 0.15)'
  }
  // Pagination: {
  //   colorBgContainer: lightTheme['--color-brand-primary']
  // }
}
