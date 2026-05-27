import React, { useState, useEffect } from 'react';
import { Checkbox, InputNumber, Button, Divider, Typography, Card, Spin, Empty, message } from 'antd';
import { DeleteOutlined, ShoppingCartOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import ApiService from '../services/ApiService';
import { formatPrice } from '../utils/helpers';

const { Title, Text } = Typography;

export default function Cart() {
    const [cartItems, setCartItems] = useState([]);
    const [selectedIds, setSelectedIds] = useState([]);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    // 从后端获取购物车数据
    const fetchCart = () => {
        setLoading(true);
        ApiService.cart.getItems()
            .then(data => {
                setCartItems(data || []);
                setLoading(false);
            })
            .catch(err => {
                console.error('获取购物车失败:', err);
                if (err.message && err.message.includes('未登录')) {
                    message.warning('请先登录');
                    navigate('/login');
                } else {
                    message.error('获取购物车失败');
                }
                setLoading(false);
            });
    };

    useEffect(() => {
        fetchCart();
    }, []);

    // 修改数量
    const handleQuantityChange = (bookId, quantity) => {
        if (quantity < 1) return;
        ApiService.cart.updateItem(bookId, quantity)
            .then(() => {
                // 更新本地状态
                setCartItems(prev => prev.map(item =>
                    item.bookId === bookId ? { ...item, quantity } : item
                ));
            })
            .catch(err => {
                message.error('更新数量失败');
            });
    };

    // 删除单个商品
    const handleRemove = (bookId) => {
        ApiService.cart.removeItem(bookId)
            .then(() => {
                setCartItems(prev => prev.filter(item => item.bookId !== bookId));
                setSelectedIds(prev => prev.filter(id => id !== bookId));
                message.success('已移除');
            })
            .catch(err => {
                message.error('删除失败');
            });
    };

    // 删除选中商品
    const handleRemoveSelected = () => {
        if (selectedIds.length === 0) {
            message.warning('请先选择商品');
            return;
        }
        Promise.all(selectedIds.map(bookId => ApiService.cart.removeItem(bookId)))
            .then(() => {
                setCartItems(prev => prev.filter(item => !selectedIds.includes(item.bookId)));
                setSelectedIds([]);
                message.success('已移除选中商品');
            })
            .catch(err => {
                message.error('删除失败');
                fetchCart(); // 重新获取以保持同步
            });
    };

    // 全选
    const handleSelectAll = (e) => {
        if (e.target.checked) {
            setSelectedIds(cartItems.map(item => item.bookId));
        } else {
            setSelectedIds([]);
        }
    };

    // 单选
    const handleSelectOne = (bookId) => {
        if (selectedIds.includes(bookId)) {
            setSelectedIds(prev => prev.filter(id => id !== bookId));
        } else {
            setSelectedIds(prev => [...prev, bookId]);
        }
    };

    // 去结算（下单）
    const handleCheckout = () => {
        if (selectedIds.length === 0) {
            message.warning('请先选择商品');
            return;
        }
        const selectedItems = cartItems.filter(item => selectedIds.includes(item.bookId));
        ApiService.order.create(selectedItems)
            .then(() => {
                message.success('下单成功！');
                // 下单后清空已选商品的购物车
                Promise.all(selectedIds.map(bookId => ApiService.cart.removeItem(bookId)))
                    .then(() => {
                        setCartItems(prev => prev.filter(item => !selectedIds.includes(item.bookId)));
                        setSelectedIds([]);
                    });
                navigate('/orders');
            })
            .catch(err => {
                message.error('下单失败：' + err.message);
            });
    };

    // 计算总价
    const totalPrice = cartItems
        .filter(item => selectedIds.includes(item.bookId))
        .reduce((sum, item) => sum + (item.price || 0) * (item.quantity || 1), 0)
        .toFixed(2);

    if (loading) {
        return (
            <div style={{ textAlign: 'center', padding: '5rem' }}>
                <Spin size="large" />
            </div>
        );
    }

    if (cartItems.length === 0) {
        return (
            <div className="cart-page-container">
                <Title level={2} style={{ marginBottom: 24 }}>🛒 我的购物车</Title>
                <Empty
                    description="购物车是空的"
                    image={Empty.PRESENTED_IMAGE_SIMPLE}
                >
                    <Button type="primary" onClick={() => navigate('/')}>
                        去逛逛
                    </Button>
                </Empty>
            </div>
        );
    }

    return (
        <div className="cart-page-container">
            <Title level={2} style={{ marginBottom: 24 }}>🛒 我的购物车</Title>

            <Card bordered={false} className="cart-list-card">
                {/* 商品列表 */}
                <div className="cart-items-list">
                    {cartItems.map(item => (
                        <div key={item.bookId} className="cart-item-row">
                            {/* 1. 复选框 */}
                            <div className="cart-item-checkbox-col">
                                <Checkbox 
                                    checked={selectedIds.includes(item.bookId)}
                                    onChange={() => handleSelectOne(item.bookId)}
                                />
                            </div>

                            {/* 2. 商品图片 */}
                            <div className="cart-item-image-col">
                                <img src={item.image} alt={item.title} />
                            </div>

                            {/* 3. 商品信息 */}
                            <div className="cart-item-info-col">
                                <Text strong style={{ fontSize: 16 }}>{item.title}</Text>
                                <br />
                                <Text type="secondary">{item.author}</Text>
                            </div>

                            {/* 4. 单价 */}
                            <div className="cart-item-price-col">
                                <Text>{formatPrice(item.price)}</Text>
                            </div>

                            {/* 5. 数量控制 */}
                            <div className="cart-item-quantity-col">
                                <InputNumber 
                                    min={1} 
                                    value={item.quantity} 
                                    onChange={(val) => handleQuantityChange(item.bookId, val)}
                                    style={{ width: 80 }}
                                />
                            </div>

                            {/* 6. 小计 */}
                            <div className="cart-item-subtotal-col">
                                <Text strong style={{ color: '#ff4d4f' }}>
                                    {formatPrice((item.price || 0) * (item.quantity || 1))}
                                </Text>
                            </div>

                            {/* 7. 删除按钮 */}
                            <div className="cart-item-action-col">
                                <Button 
                                    type="text" 
                                    danger 
                                    icon={<DeleteOutlined />}
                                    onClick={() => handleRemove(item.bookId)}
                                >
                                    删除
                                </Button>
                            </div>
                        </div>
                    ))}
                </div>

                <Divider />

                {/* 底部结算栏 */}
                <div className="cart-footer-bar">
                    <div className="footer-left">
                        <Checkbox 
                            checked={selectedIds.length === cartItems.length && cartItems.length > 0}
                            indeterminate={selectedIds.length > 0 && selectedIds.length < cartItems.length}
                            onChange={handleSelectAll}
                        >
                            全选
                        </Checkbox>
                        <Button type="link" danger style={{ marginLeft: 16 }} onClick={handleRemoveSelected}>
                            删除选中商品
                        </Button>
                    </div>

                    <div className="footer-right">
                        <Text style={{ marginRight: 8 }}>总计：</Text>
                        <Text strong style={{ fontSize: 20, color: '#ff4d4f', marginRight: 24 }}>
                            ¥{totalPrice}
                        </Text>
                        <Button type="primary" size="large" onClick={handleCheckout}>
                            去结算（{selectedIds.length}件）
                        </Button>
                    </div>
                </div>
            </Card>
        </div>
    );
}
