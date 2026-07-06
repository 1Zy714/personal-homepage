import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import Home from '../views/Home.vue'
import Projects from '../views/Projects.vue'
import Blog from '../views/Blog.vue'
import BlogPost from '../views/BlogPost.vue'
import Skills from '../views/Skills.vue'
import Contact from '../views/Contact.vue'
import NotFound from '../views/NotFound.vue'

const routes: RouteRecordRaw[] = [
  // 公开页面
  { path: '/', name: 'Home', component: Home },
  { path: '/projects', name: 'Projects', component: Projects },
  { path: '/blog', name: 'Blog', component: Blog },
  { path: '/blog/:id', name: 'BlogPost', component: BlogPost },
  { path: '/skills', name: 'Skills', component: Skills },
  { path: '/contact', name: 'Contact', component: Contact },
  { path: '/ai', name: 'AIAssistant', component: () => import('../views/AIAssistant.vue') },
  { path: '/tools', name: 'Tools', component: () => import('../views/Tools.vue') },

  // 登录
  { path: '/auth', name: 'Auth', component: () => import('../views/Auth.vue') },

  // 管理后台（需要登录）
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/Dashboard.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/projects',
    name: 'AdminProjects',
    component: () => import('../views/admin/Projects.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/projects/new',
    name: 'AdminProjectNew',
    component: () => import('../views/admin/ProjectForm.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/projects/:id/edit',
    name: 'AdminProjectEdit',
    component: () => import('../views/admin/ProjectForm.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/blogs',
    name: 'AdminBlogs',
    component: () => import('../views/admin/Blogs.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/blogs/new',
    name: 'AdminBlogNew',
    component: () => import('../views/admin/BlogForm.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/blogs/:id/edit',
    name: 'AdminBlogEdit',
    component: () => import('../views/admin/BlogForm.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/admin/contacts',
    name: 'AdminContacts',
    component: () => import('../views/admin/Contacts.vue'),
    meta: { requiresAuth: true },
  },

  // 404
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: NotFound },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫 - 需要登录的页面自动跳转
router.beforeEach((to, _from, next) => {
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (!token) {
      next({ name: 'Auth', query: { redirect: to.fullPath } })
      return
    }
  }
  next()
})

export default router
