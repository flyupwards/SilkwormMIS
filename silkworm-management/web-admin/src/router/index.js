import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据大屏', icon: 'DataAnalysis' }
      },
      {
        path: 'strain',
        name: 'Strain',
        component: () => import('@/views/strain/index.vue'),
        meta: { title: '蚕种品系', icon: 'Collection' }
      },
      {
        path: 'breeding',
        name: 'Breeding',
        component: () => import('@/views/breeding/index.vue'),
        meta: { title: '繁育批次', icon: 'TrendCharts' }
      },
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('@/views/inventory/index.vue'),
        meta: { title: '库存管理', icon: 'Goods' }
      },
      {
        path: 'stock-in',
        name: 'StockIn',
        component: () => import('@/views/stock-in/index.vue'),
        meta: { title: '入库管理', icon: 'Bottom' }
      },
      {
        path: 'stock-out',
        name: 'StockOut',
        component: () => import('@/views/stock-out/index.vue'),
        meta: { title: '出库管理', icon: 'Top' }
      },
      {
        path: 'warehouse',
        name: 'Warehouse',
        component: () => import('@/views/warehouse/index.vue'),
        meta: { title: '仓库管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'quality',
        name: 'Quality',
        component: () => import('@/views/quality/index.vue'),
        meta: { title: '质量质检', icon: 'Medal' }
      },
      {
        path: 'farmer',
        name: 'Farmer',
        component: () => import('@/views/farmer/index.vue'),
        meta: { title: '农户档案', icon: 'User' }
      },
      {
        path: 'traceability',
        name: 'Traceability',
        component: () => import('@/views/traceability/index.vue'),
        meta: { title: '蚕种溯源', icon: 'Connection' }
      },
      {
        path: 'report',
        name: 'Report',
        component: () => import('@/views/report/index.vue'),
        meta: { title: '养殖上报', icon: 'Document' }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/index.vue'),
        meta: { title: '消息通知', icon: 'Bell' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'Avatar' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 蚕种信息管理系统` : '蚕种信息管理系统'
  const token = localStorage.getItem('token')
  if (to.meta.noAuth) {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
