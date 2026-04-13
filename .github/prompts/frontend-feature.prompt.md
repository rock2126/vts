---
description: "在 vts-client 或 vts-crm-manager 前端项目中新增一个页面、功能或接口调用。提供项目名、页面/功能名和功能描述。触发词: 前端新增, 新页面, 新组件, vts-client, vts-crm-manager, React, ProTable, ProForm"
argument-hint: "项目名, 功能名, 功能描述 (e.g. vts-crm-manager, 活动列表页, 展示所有活动并支持分页搜索和导出)"
agent: "agent"
tools: [read, edit, search]
---

根据以下信息，在 VTS 前端项目中完整实现一个新功能，严格遵循 UmiJS + Ant Design Pro 规范。

## 输入

请用户提供（若未提供则询问）：
1. **项目** (`vts-client` 客户端 or `vts-crm-manager` 后台管理)
2. **页面/功能名** (如 `ActivityList`, `CustomerDetail`)
3. **功能描述** (如 "分页展示活动列表，支持关键词搜索，支持 Excel 导出")
4. **对应后端 API 路径** (如 `/tradeActivityApi/page`)
5. **数据字段** (如 `id, name, startTime, endTime, status`)

## 执行步骤

### Step 1 — 读取现有结构

vts-crm-manager 路径：`vts-crm-manager/src/pages/admin/{module}/`
vts-client 路径：`vts-client/src/pages/admin/{module}/`

- 读取一个相似页面（如 `payment/` 或 `activity/`），了解文件组织方式
- 读取 `utils/request.ts` 了解请求封装方式
- 读取 `requestErrorConfig.ts` 了解错误处理

### Step 2 — 定义 API 调用函数

在 `src/services/{module}/index.ts` 中添加（如文件不存在则新建）：
```typescript
import { request } from '@/utils/request'

/** 分页查询 */
export const getActivityPage = (params: API.ActivityQueryDTO) =>
  request<API.PageResult<API.ActivityVO>>('/tradeActivityApi/page', {
    method: 'GET',
    params,
  })

/** 导出（vts-crm-manager 专用） */
export const exportActivity = (params: API.ActivityQueryDTO) =>
  request('/tradeActivityApi/export', {
    method: 'GET',
    params,
    isExport: true,  // 触发 blob 下载
  })
```

### Step 3 — 创建页面文件

**列表页** (`index.tsx`)，使用 ProTable：
```tsx
import { ProTable } from '@ant-design/pro-components'
import { getActivityPage } from '@/services/activity'

const ActivityList: React.FC = () => {
  return (
    <ProTable
      columns={columns}
      request={async (params) => {
        const res = await getActivityPage(params)
        return { data: res.records, success: res.success, total: res.total }
      }}
      rowKey="id"
      search={{ labelWidth: 'auto' }}
      toolBarRender={() => [
        <Button key="export" onClick={handleExport}>导出</Button>
      ]}
    />
  )
}
```

**表单弹窗** (`components/EditModal.tsx`)，使用 ModalForm：
```tsx
import { ModalForm, ProFormText, ProFormDatePicker } from '@ant-design/pro-components'

const EditModal: React.FC<{ onSuccess: () => void }> = ({ onSuccess }) => {
  return (
    <ModalForm
      title="新增活动"
      trigger={<Button type="primary">新增</Button>}
      onFinish={async (values) => {
        await createActivity(values)
        onSuccess()
        return true
      }}
    >
      <ProFormText name="name" label="活动名称" rules={[{ required: true }]} />
      <ProFormDatePicker name="startTime" label="开始时间" />
    </ModalForm>
  )
}
```

### Step 4 — 注册路由

在 `config/routes.ts` 中添加路由项：
```typescript
{
  path: '/admin/activity',
  component: './admin/activity',
  name: '活动管理',
  icon: 'gift',
}
```

### Step 5 — 提示验证

提示用户：
```bash
cd vts-crm-manager   # 或 vts-client
npm run dev
```
检查页面路由是否可访问，控制台是否有 TS 类型错误。

## 关键规范

| 场景 | 组件/用法 |
|------|-----------|
| 数据列表 | `ProTable` (不用裸 antd `Table`) |
| 搜索表单 | `ProTable` 内置 `search` (不单独写 Form) |
| 新增/编辑弹窗 | `ModalForm` (不用 Modal + Form 组合) |
| 抽屉表单 | `DrawerForm` |
| 简单表单页 | `ProForm` |
| 删除确认 | `Modal.confirm` 或 `DeleteConfirmModal` 组件 |
| 请求 | `utils/request.ts` 封装，不直接用 axios |
| 导出 | request 传 `isExport: true`（仅 vts-crm-manager） |
| 金额展示 | 字符串接收，用 `big.js` 计算，不用 `number` |
| 状态文案 | 用字典 / ProTable `valueEnum`，不硬编码中文 |
