import React, { useState, useEffect } from 'react';
import { Card, Tag, Button, Typography, Divider, Space, Spin, Empty, message } from 'antd';
import { ClockCircleOutlined, CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import ApiService from '../services/ApiService';
import { formatPrice, formatDate, getOrderStatusText, getOrderStatusColor } from '../utils/helpers';

const { Title, Text, Paragraph } = Typography;

// 辅助函数：根据状态返回不同的 Tag 颜色和图标
const getStatusConfig = (status) => {
    switch (status) {
        case 'pending':
            return { color: 'orange', icon: <ClockCircleOutlined />, text: '待付款' };
        case 'paid':
            return { color: 'blue', icon: <CheckCircleOutlined />, text: '已付款' };
        case 'shipped':
            return { color: 'cyan', icon: <CheckCircleOutlined />, text: '已发货' };
        case 'completed':
            return { color: 'green', icon: <CheckCircleOutlined />, text: '已完成' };
        case 'cancelled':
            return { color: 'default', icon: <CloseCircleOutlined />, text: '已取消' };
        default:
            return { color: 'default', text: '未知状态' };
    }
};

export default function Orders() {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    // 从后端获取订单数据
    const fetchOrders = () => {
        setLoading(true);
        ApiService.order.getAll()
            .then(data => {
                setOrders(data || []);
                setLoading(false);
            })
            .catch(err => {
                console.error('获取订单失败:', err);
                if (err.message && err.message.includes('未登录')) {
                    message.warning('请先登录');
                    navigate('/login');
                } else {
                    message.error('获取订单失败');
                }
                setLoading(false);
            });
    };

    useEffect(() => {
        fetchOrders();
    }, []);

    // 取消订单
    const handleCancelOrder = (orderId) => {
        ApiService.order.cancel(orderId)
            .then(() => {
                message.success('订单已取消');
                fetchOrders(); // 刷新订单列表
            })
            .catch(err => {
                message.error(err.message || '取消失败');
            });
    };

    // 付款
    const handlePayOrder = (orderId) => {
        ApiService.order.updateStatus(orderId, 'paid')
            .then(() => {
                message.success('付款成功');
                fetchOrders();
            })
            .catch(err => {
                message.error(err.message || '付款失败');
            });
    };

    if (loading) {
        return (
            <div style={{ textAlign: 'center', padding: '5rem' }}>
                <Spin size="large" />
            </div>
        );
    }

    if (orders.length === 0) {
        return (
            <div className="orders-page-container">
                <Title level={2} style={{ marginBottom: 24 }}>📋 我的订单</Title>
                <Empty
                    description="暂无订单"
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
        <div className="orders-page-container">
            <Title level={2} style={{ marginBottom: 24 }}>📋 我的订单</Title>

            <Space direction="vertical" size="large" style={{ width: '100%' }}>
                {orders.map((order) => {
                    const statusConfig = getStatusConfig(order.status);
                    const orderItems = order.items || [];
                    // 计算该订单总价
                    const orderTotal = order.totalAmount || orderItems.reduce((sum, item) => sum + (item.price || 0) * (item.quantity || 1), 0);

                    return (
                        <Card 
                            key={order.id} 
                            bordered={false} 
                            className="order-card"
                            title={
                                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                    <Text type="secondary">订单号：{order.orderNumber || order.id}</Text>
                                    <Tag color={statusConfig.color} icon={statusConfig.icon}>
                                        {statusConfig.text}
                                    </Tag>
                                </div>
                            }
                            extra={<Text type="secondary" style={{ fontSize: 12 }}>{formatDate(order.createdAt)}</Text>}
                        >
                            {/* 商品列表 */}
                            {orderItems.map((item, index) => (
                                <div key={item.bookId || index} className="order-item-row">
                                    <img src={item.image} alt={item.title} className="order-item-img" />
                                    <div className="order-item-details">
                                        <Text strong>{item.title}</Text>
                                        <Paragraph type="secondary" style={{ margin: '4px 0 0 0', fontSize: 12 }}>
                                            {item.author}
                                        </Paragraph>
                                    </div>
                                    <div className="order-item-meta">
                                        <Text type="secondary">x{item.quantity}</Text>
                                        <Text strong style={{ marginLeft: 16, color: '#ff4d4f' }}>
                                            {formatPrice((item.price || 0) * (item.quantity || 1))}
                                        </Text>
                                    </div>
                                </div>
                            ))}

                            <Divider style={{ margin: '16px 0' }} />

                            {/* 底部操作栏 */}
                            <div className="order-footer">
                                <div className="footer-total">
                                    <Text type="secondary">共 {orderItems.length} 件商品，总计：</Text>
                                    <Text strong style={{ fontSize: 18, color: '#ff4d4f', marginLeft: 8 }}>
                                        {formatPrice(orderTotal)}
                                    </Text>
                                </div>
                                
                                <div className="footer-actions">
                                    {order.status === 'pending' && (
                                        <>
                                            <Button danger ghost onClick={() => handleCancelOrder(order.id)}>取消订单</Button>
                                            <Button type="primary" onClick={() => handlePayOrder(order.id)}>立即付款</Button>
                                        </>
                                    )}
                                    {order.status === 'completed' && (
                                        <Button type="default">查看物流</Button>
                                    )}
                                    {order.status === 'shipped' && (
                                        <Button type="primary">确认收货</Button>
                                    )}
                                </div>
                            </div>
                        </Card>
                    );
                })}
            </Space>
        </div>
    );
}
