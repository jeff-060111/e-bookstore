import React, { useState, useEffect } from 'react';
import { Form, Input, Button, Upload, Avatar, Typography, message, Radio, Space } from 'antd';
import { UserOutlined, UploadOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';

const { Title } = Typography;

export default function Profile() {
    const [form] = Form.useForm();
    const [isEditing, setIsEditing] = useState(false);
    const [avatarUrl, setAvatarUrl] = useState('/img/avatar.jpg');
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [userData, setUserData] = useState(null);
    const navigate = useNavigate();

    // 从后端获取当前用户信息
    const fetchUserInfo = () => {
        setLoading(true);
        fetch('http://localhost:8080/api/v1/users/me', {
            credentials: 'include'
        })
        .then(res => {
            if (!res.ok) {
                setLoading(false);
                if (res.status === 401) {
                    message.warning('请先登录');
                    navigate('/login');
                }
                return null;
            }
            return res.json();
        })
        .then(data => {
            if (data) {
                setUserData(data);
                form.setFieldsValue({
                    username: data.username,
                    email: data.email,
                    gender: data.gender || 'male',
                    nationality: data.nationality || '',
                    note: data.note || ''
                });
                setLoading(false);
            }
        })
        .catch(err => {
            console.error('获取用户信息失败:', err);
            message.error('获取用户信息失败，请检查后端是否启动');
            setLoading(false);
        });
    };

    useEffect(() => {
        fetchUserInfo();
    }, [form, navigate]);

    // 进入编辑模式
    const handleEdit = () => {
        setIsEditing(true);
    };

    // 取消编辑
    const handleCancel = () => {
        setIsEditing(false);
        // 恢复原始数据
        if (userData) {
            form.setFieldsValue({
                username: userData.username,
                email: userData.email,
                gender: userData.gender || 'male',
                nationality: userData.nationality || '',
                note: userData.note || ''
            });
        }
    };

    // 保存修改
    const handleSave = async () => {
        try {
            const values = await form.validateFields();
            setSaving(true);

            const response = await fetch('http://localhost:8080/api/v1/users/me', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                credentials: 'include',
                body: JSON.stringify(values)
            });

            const data = await response.json();
            
            if (response.ok) {
                message.success('保存成功！');
                setIsEditing(false);
                fetchUserInfo();
            } else {
                message.error(data.error || '保存失败');
            }
        } catch (error) {
            console.error('保存失败:', error);
        } finally {
            setSaving(false);
        }
    };

    if (loading) {
        return <div style={{ textAlign: 'center', padding: '5rem' }}>加载中...</div>;
    }

    return (
        <div className='profile-container'>
            <Title level={3} style={{ marginBottom: 32 }}>
                {isEditing ? '编辑个人资料' : '我的个人资料'}
            </Title>

            <Form
                form={form}
                layout="vertical"
                className='profile-form'
            >
                {/* 用户名（始终不可编辑） */}
                <div className='profile-name'>
                    <Form.Item
                        name="username"
                        label="用户名"
                        style={{ flex: 1 }}
                    >
                        <Input disabled />
                    </Form.Item>

                    <Form.Item
                        name="email"
                        label="邮箱"
                        style={{ flex: 1 }}
                        rules={[
                            { type: 'email', message: '请输入有效的邮箱!' }
                        ]}
                    >
                        <Input placeholder="邮箱" disabled={!isEditing} />
                    </Form.Item>
                </div>

                {/* 性别和国籍 */}
                <div className='profile-name'>
                    <Form.Item
                        name="gender"
                        label="性别"
                        style={{ flex: 1 }}
                    >
                        <Radio.Group disabled={!isEditing}>
                            <Radio value="male">男</Radio>
                            <Radio value="female">女</Radio>
                            <Radio value="other">其他</Radio>
                        </Radio.Group>
                    </Form.Item>

                    <Form.Item
                        name="nationality"
                        label="国籍"
                        style={{ flex: 1 }}
                    >
                        <Input placeholder="如：中国" disabled={!isEditing} />
                    </Form.Item>
                </div>

                {/* 头像和备注 */}
                <div className='profile-user'>
                    {isEditing && (
                        <Form.Item label="修改头像">
                            <Space direction="vertical" align="center">
                                <Avatar 
                                    size={128} 
                                    src={avatarUrl} 
                                    icon={<UserOutlined />} 
                                    className='profile-avatar'
                                />
                                <Upload
                                    accept="image/*"
                                    showUploadList={false}
                                    beforeUpload={() => false}
                                    onChange={(info) => {
                                        if (info.file.status === 'done') {
                                            const reader = new FileReader();
                                            reader.readAsDataURL(info.file.originFileObj);
                                            reader.onload = () => setAvatarUrl(reader.result);
                                        }
                                    }}
                                >
                                    <Button icon={<UploadOutlined />}>上传新头像</Button>
                                </Upload>
                            </Space>
                        </Form.Item>
                    )}

                    <Form.Item
                        name="note"
                        label="个人简介"
                        className='profile-note'
                    >
                        <Input.TextArea 
                            rows={6} 
                            placeholder="写点什么介绍自己吧..." 
                            disabled={!isEditing}
                        />
                    </Form.Item>
                </div>

                {/* 按钮区域 - 放在 Form 外面，避免被 disabled 影响 */}
                <div style={{ marginTop: 24, textAlign: 'right' }}>
                    {isEditing ? (
                        <Space>
                            <Button onClick={handleCancel}>取消</Button>
                            <Button 
                                type="primary" 
                                onClick={handleSave}
                                loading={saving}
                            >
                                保存
                            </Button>
                        </Space>
                    ) : (
                        <Button 
                            type="primary" 
                            onClick={handleEdit}
                        >
                            编辑资料
                        </Button>
                    )}
                </div>
            </Form>
        </div>
    );
}
