import { createRouter, createWebHistory, type RouteLocationNormalized } from 'vue-router'
import pinia from '../stores'
import { useAuthStore } from '../stores/auth'

const requireUserAuth = (to: RouteLocationNormalized) => {
  const authStore = useAuthStore(pinia)

  if (!authStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
}

const redirectIfUserLoggedIn = () => {
  const authStore = useAuthStore(pinia)
  if (authStore.isUserLoggedIn) {
    return '/user'
  }
}

const redirectIfAdminLoggedIn = () => {
  const authStore = useAuthStore(pinia)
  if (authStore.isAdminLoggedIn) {
    return '/admin/dashboard'
  }
}

const requireAdminAuth = (to: RouteLocationNormalized) => {
  const authStore = useAuthStore(pinia)

  if (!authStore.isAdminLoggedIn) {
    return { path: '/admin/login', query: { redirect: to.fullPath } }
  }
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/user',
    },
    {
      path: '/login',
      name: 'login',
      beforeEnter: redirectIfUserLoggedIn,
      component: () => import('../views/user/Login.vue'),
    },
    {
      path: '/user',
      beforeEnter: requireUserAuth,
      component: () => import('../layout/UserLayout.vue'),
      children: [
        {
          path: '',
          name: 'user-home',
          component: () => import('../views/user/Home.vue'),
        },
        {
          path: 'product/:id',
          name: 'user-product-detail',
          component: () => import('../views/user/ProductDetail.vue'),
        },
        {
          path: 'publish',
          name: 'user-publish-product',
          component: () => import('../views/user/PublishProduct.vue'),
        },
        {
          path: 'my-products',
          name: 'user-my-products',
          component: () => import('../views/user/MyProducts.vue'),
        },
        {
          path: 'favorites',
          name: 'user-favorites',
          component: () => import('../views/user/Favorites.vue'),
        },
        {
          path: 'messages',
          name: 'user-messages',
          component: () => import('../views/user/Messages.vue'),
        },
        {
          path: 'orders',
          name: 'user-order-list',
          component: () => import('../views/user/order/OrderList.vue'),
        },
        {
          path: 'orders/:orderNo',
          name: 'user-order-detail',
          component: () => import('../views/user/order/OrderDetail.vue'),
        },
        {
          path: 'pay',
          name: 'user-pay-page',
          component: () => import('../views/user/order/PayPage.vue'),
        },
        {
          path: 'profile',
          name: 'user-profile',
          component: () => import('../views/user/Profile.vue'),
        },
        {
          path: 'address',
          name: 'user-address-manage',
          component: () => import('../views/user/AddressManage.vue'),
        },
      ],
    },
    {
      path: '/admin/login',
      name: 'admin-login',
      beforeEnter: redirectIfAdminLoggedIn,
      component: () => import('../views/admin/Login.vue'),
    },
    {
      path: '/admin',
      beforeEnter: requireAdminAuth,
      component: () => import('../layout/AdminLayout.vue'),
      redirect: '/admin/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'admin-dashboard',
          component: () => import('../views/admin/Dashboard.vue'),
        },
        {
          path: 'users',
          name: 'admin-users',
          component: () => import('../views/admin/UserManage.vue'),
        },
        {
          path: 'product-audit',
          name: 'admin-product-audit',
          component: () => import('../views/admin/ProductAudit.vue'),
        },
        {
          path: 'orders',
          name: 'admin-orders',
          component: () => import('../views/admin/OrderManage.vue'),
        },
        {
          path: 'aftersales',
          name: 'admin-aftersales',
          component: () => import('../views/admin/AfterSaleManage.vue'),
        },
        {
          path: 'categories',
          name: 'admin-categories',
          component: () => import('../views/admin/CategoryManage.vue'),
        },
        {
          path: 'reports',
          name: 'admin-reports',
          component: () => import('../views/admin/ReportManage.vue'),
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('../views/NotFoundView.vue'),
    },
  ],
})

export default router
