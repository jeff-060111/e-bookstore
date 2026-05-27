// API服务层 - 统一管理所有API调用
class ApiService {
  // 基础URL
  static BASE_URL = 'http://localhost:8080/api/v1';
  
  // 通用请求方法
  static async request(endpoint, options = {}) {
    const url = `${this.BASE_URL}${endpoint}`;
    const defaultOptions = {
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include', // 包含cookie，用于session认证
    };
    
    const finalOptions = { ...defaultOptions, ...options };
    
    try {
      const response = await fetch(url, finalOptions);
      
      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`HTTP ${response.status}: ${errorText}`);
      }
      
      // 检查响应内容类型
      const contentType = response.headers.get('content-type');
      if (contentType && contentType.includes('application/json')) {
        return await response.json();
      } else {
        return await response.text();
      }
    } catch (error) {
      console.error('API请求失败:', error);
      throw error;
    }
  }
  
  // 用户相关API
  static user = {
    // 注册
    register: (userData) => {
      return ApiService.request('/users/register', {
        method: 'POST',
        body: JSON.stringify(userData),
      });
    },
    
    // 登录
    login: (loginData) => {
      return ApiService.request('/users/login', {
        method: 'POST',
        body: JSON.stringify(loginData),
      });
    },
    
    // 获取当前用户信息
    getCurrentUser: () => {
      return ApiService.request('/users/me');
    },
    
    // 更新用户信息
    updateUser: (userData) => {
      return ApiService.request('/users/me', {
        method: 'PUT',
        body: JSON.stringify(userData),
      });
    },
    
    // 登出
    logout: () => {
      return ApiService.request('/users/logout', {
        method: 'POST',
      });
    },
  };
  
  // 书籍相关API
  static book = {
    // 获取所有书籍
    getAll: () => {
      return ApiService.request('/books');
    },
    
    // 获取单本书籍
    getById: (id) => {
      return ApiService.request(`/book/${id}`);
    },
    
    // 按分类获取书籍
    getByCategory: (category) => {
      return ApiService.request(`/books/category/${category}`);
    },
    
    // 搜索书籍
    search: (keyword) => {
      return ApiService.request(`/books/search?keyword=${encodeURIComponent(keyword)}`);
    },
  };
  
  // 购物车相关API
  static cart = {
    // 添加商品到购物车
    addItem: (bookId, quantity = 1) => {
      return ApiService.request('/cart/add', {
        method: 'POST',
        body: JSON.stringify({ bookId, quantity }),
      });
    },
    
    // 获取购物车列表
    getItems: () => {
      return ApiService.request('/cart');
    },
    
    // 更新购物车商品数量
    updateItem: (bookId, quantity) => {
      return ApiService.request('/cart/update', {
        method: 'PUT',
        body: JSON.stringify({ bookId, quantity }),
      });
    },
    
    // 移除购物车商品
    removeItem: (bookId) => {
      return ApiService.request('/cart/remove', {
        method: 'DELETE',
        body: JSON.stringify({ bookId }),
      });
    },
    
    // 清空购物车
    clear: () => {
      return ApiService.request('/cart/clear', {
        method: 'DELETE',
      });
    },
    
    // 获取购物车商品数量
    getCount: () => {
      return ApiService.request('/cart/count');
    },
  };
  
  // 订单相关API
  static order = {
    // 创建订单
    create: (cartItems) => {
      return ApiService.request('/orders', {
        method: 'POST',
        body: JSON.stringify(cartItems),
      });
    },
    
    // 获取订单列表
    getAll: () => {
      return ApiService.request('/orders');
    },
    
    // 获取订单详情
    getById: (id) => {
      return ApiService.request(`/orders/${id}`);
    },
    
    // 更新订单状态
    updateStatus: (id, status) => {
      return ApiService.request(`/orders/${id}/status`, {
        method: 'PUT',
        body: JSON.stringify({ status }),
      });
    },
    
    // 取消订单
    cancel: (id) => {
      return ApiService.request(`/orders/${id}/cancel`, {
        method: 'PUT',
      });
    },
  };
}

export default ApiService;