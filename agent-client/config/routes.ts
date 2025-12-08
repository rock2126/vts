/**
 * @name umi 的路由配置
 * @description 只支持 path,component,routes,redirect,wrappers,name,icon 的配置
 * @param path  path 只支持两种占位符配置，第一种是动态参数 :id 的形式，第二种是 * 通配符，通配符只能出现路由字符串的最后。
 * @param component 配置 location 和 path 匹配后用于渲染的 React 组件路径。可以是绝对路径，也可以是相对路径，如果是相对路径，会从 src/pages 开始找起。
 * @param routes 配置子路由，通常在需要为多个路径增加 layout 组件时使用。
 * @param redirect 配置路由跳转
 * @param wrappers 配置路由组件的包装组件，通过包装组件可以为当前的路由组件组合进更多的功能。 比如，可以用于路由级别的权限校验
 * @param name 配置路由的标题，默认读取国际化文件 menu.ts 中 menu.xxxx 的值，如配置 name 为 login，则读取 menu.ts 中 menu.login 的取值作为标题
 * @param icon 配置路由的图标，取值参考 https://ant.design/components/icon-cn， 注意去除风格后缀和大小写，如想要配置图标为 <StepBackwardOutlined /> 则取值应为 stepBackward 或 StepBackward，如想要配置图标为 <UserOutlined /> 则取值应为 user 或者 User
 * @doc https://umijs.org/docs/guides/routes
 *
 * 路由配置完成后，访问页面即可看到效果，如果需要在菜单中显示，需要配置 name，icon，hideChildrenInMenu等来辅助生成菜单。

    具体值如下：

    name:string 配置菜单的 name，如果配置了国际化，name 为国际化的 key。
    icon:string 配置菜单的图标，默认使用 antd 的 icon 名，默认不适用二级菜单的 icon。
    access:string 权限配置，需要预先配置权限
    hideChildrenInMenu:true 不需要展示 children 时
    hideInMenu:true 可以在菜单中不展示这个路由，包括子路由。
    hideInBreadcrumb:true 可以在面包屑中不展示这个路由，包括子路由。
    headerRender:false 当前路由不展示顶栏
    footerRender:false 当前路由不展示页脚
    menuRender: false 当前路由不展示菜单
    menuHeaderRender: false 当前路由不展示菜单顶栏
    parentKeys: string[] 当此节点被选中的时候也会选中 parentKeys 的节点
    flatMenu 子项往上提，只是不展示父菜单
 */

/**
 * export default [
  {
    path: '/user',
    component: '../layouts/UserLayout',
    routes: [
      {
        // path 支持为一个 url，必须要以 http 开头
        path: 'https://pro.ant.design/docs/getting-started-cn',
        target: '_blank', // 点击新窗口打开
        name: '文档',
      },
      {
        // 访问路由，以 / 开头为绝对路径
        path: '/user/login',
        // ./Page ->src/pages/Login
        component: './NewPage',
      },
      {
        // 访问路由，如果不是以 / 开头会拼接父路由
        // reg -> /user/reg
        path: 'reg',
        // ./Page ->src/pages/Reg
        component: '../layouts/NewPage2',
      },
    ],
  },
];
*/

export default [
  // web端路由
  {
    path: '/'
    // component: '@/layouts/AppLayout'
  },
  {
    path: '/:lng/home',
    name: 'home',
    icon: 'icon-shouye',
    component: './admin/home',
    wrappers: ['@/layouts/AppLayout'],
    access: 'canAdmin' // 权限配置
  },
  {
    path: '/:lng/customer',
    name: 'customer',
    icon: 'icon-kehuliebiao',
    component: './admin/customer',
    wrappers: ['@/layouts/AppLayout'],
    access: 'canAdmin' // 权限配置
  },
  {
    path: '/:lng/rebate',
    name: 'rebate',
    icon: 'icon-yongjinxiangqing',
    component: './admin/rebate',
    wrappers: ['@/layouts/AppLayout'],
    access: 'canAdmin' // 权限配置
  },
  {
    path: '/:lng/rebate/detail/:uid',
    name: 'rebateDetail',
    component: './admin/rebateDetail',
    hideInMenu: true,
    access: 'canAdmin' // 权限配置
  },
  {
    path: '/:lng/withdrawal',
    name: 'withdrawal',
    icon: 'icon-tixian',
    component: './admin/withdrawal',
    wrappers: ['@/layouts/AppLayout'],
    access: 'canAdmin' // 权限配置
  },
  {
    path: '/:lng/link',
    name: 'link',
    icon: 'icon-a-bianzu16',
    component: './admin/link',
    wrappers: ['@/layouts/AppLayout'],
    access: 'canAdmin' // 权限配置
  },
  {
    path: '/:lng/customer/level/:uid',
    name: 'level',
    component: './admin/level',
    hideInMenu: true,
    access: 'canAdmin' // 权限配置
  },
  {
    path: '/:lng/user',
    layout: false,
    component: '@/layouts/AdminBasicLayout',
    routes: [
      {
        name: 'login',
        path: '/:lng/user/login',
        component: './user/login',
        hideInMenu: true
      },
      {
        name: 'register',
        path: '/:lng/user/register',
        component: './user/register',
        hideInMenu: true
      },
      {
        name: 'resetPassword',
        path: '/:lng/user/reset',
        component: './user/resetPw',
        hideInMenu: true
      },
      {
        path: '/:lng/user/smart-kefu',
        component: './webapp/pages/SalesmartKefu',
        hideInMenu: true
      }
    ]
  },
  {
    path: '/:lng/search/:title',
    name: 'search',
    component: './admin/search',
    hideInMenu: true,
    access: 'canAdmin' // 权限配置
  },
  /* ------------------------------- PageViewer ------------------------------- */
  {
    path: '/:lng/viewer',
    layout: false,
    component: '@/layouts/AdminBasicLayout',
    routes: [
      {
        path: '/:lng/viewer/markdown',
        component: './webapp/pages/Viewer/MarkdownPageViewer',
        access: 'canAdmin' // 权限配置
      }
    ]
  },
  // salesmartly客服

  // ======================== 移动端页面路由 end ======================
  {
    path: '*',
    layout: false,
    component: './404'
  }
]
