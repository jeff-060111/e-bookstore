// 工具函数库

// 格式化价格
export const formatPrice = (price) => {
  if (typeof price === 'number') {
    return `¥${price.toFixed(2)}`;
  }
  if (typeof price === 'string') {
    const num = parseFloat(price);
    return `¥${num.toFixed(2)}`;
  }
  return '¥0.00';
};

// 格式化日期
export const formatDate = (date) => {
  if (!date) return '';
  
  const d = new Date(date);
  return d.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
};

// 获取订单状态显示
export const getOrderStatusText = (status) => {
  const statusMap = {
    pending: '待支付',
    paid: '已支付',
    shipped: '已发货',
    completed: '已完成',
    cancelled: '已取消',
  };
  return statusMap[status] || status;
};

// 获取订单状态颜色
export const getOrderStatusColor = (status) => {
  const colorMap = {
    pending: 'orange',
    paid: 'blue',
    shipped: 'green',
    completed: 'green',
    cancelled: 'red',
  };
  return colorMap[status] || 'default';
};

// 防抖函数
export const debounce = (func, wait) => {
  let timeout;
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout);
      func(...args);
    };
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
  };
};

// 节流函数
export const throttle = (func, limit) => {
  let inThrottle;
  return function(...args) {
    if (!inThrottle) {
      func.apply(this, args);
      inThrottle = true;
      setTimeout(() => (inThrottle = false), limit);
    }
  };
};

// 本地存储工具
export const storage = {
  set: (key, value) => {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch (e) {
      console.error('LocalStorage保存失败:', e);
    }
  },
  
  get: (key) => {
    try {
      const item = localStorage.getItem(key);
      return item ? JSON.parse(item) : null;
    } catch (e) {
      console.error('LocalStorage读取失败:', e);
      return null;
    }
  },
  
  remove: (key) => {
    try {
      localStorage.removeItem(key);
    } catch (e) {
      console.error('LocalStorage删除失败:', e);
    }
  },
  
  clear: () => {
    try {
      localStorage.clear();
    } catch (e) {
      console.error('LocalStorage清空失败:', e);
    }
  },
};

// 验证函数
export const validators = {
  email: (email) => {
    const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return re.test(email);
  },
  
  username: (username) => {
    return username.length >= 3 && username.length <= 20;
  },
  
  password: (password) => {
    return password.length >= 6;
  },
  
  phone: (phone) => {
    const re = /^1[3-9]\d{9}$/;
    return re.test(phone);
  },
};

// 生成随机ID
export const generateId = () => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2);
};