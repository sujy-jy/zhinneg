#!/usr/bin/env python3
"""
等级权益系统API测试脚本
直接测试后端API接口
"""

import requests
import sys

BASE_URL = "http://localhost:8080/api"

def test_level_api():
    """测试等级相关API"""
    print("=" * 60)
    print("测试等级权益系统API")
    print("=" * 60)
    
    # 1. 测试获取等级配置
    print("\n[1/5] 测试获取等级配置...")
    try:
        response = requests.get(f"{BASE_URL}/level/configs", timeout=10)
        if response.status_code == 200:
            configs = response.json()
            print(f"✓ 等级配置API正常，返回{len(configs)}个等级")
            for config in configs:
                print(f"  - {config.get('levelName')}: 需{config.get('minPoints')}积分")
        else:
            print(f"✗ 等级配置API返回状态码: {response.status_code}")
    except Exception as e:
        print(f"✗ 等级配置API调用失败: {e}")
    
    # 2. 测试获取所有商品
    print("\n[2/5] 测试获取权益商品...")
    try:
        response = requests.get(f"{BASE_URL}/rewards/list", timeout=10)
        if response.status_code == 200:
            rewards = response.json()
            print(f"✓ 商品列表API正常，返回{len(rewards)}个商品")
            for reward in rewards[:3]:  # 只显示前3个
                print(f"  - {reward.get('name')}: {reward.get('points')}积分 (需等级{reward.get('levelRequired')})")
        else:
            print(f"✗ 商品列表API返回状态码: {response.status_code}")
    except Exception as e:
        print(f"✗ 商品列表API调用失败: {e}")
    
    # 3. 测试获取虚拟钱包信息
    print("\n[3/5] 测试获取虚拟钱包...")
    try:
        response = requests.get(f"{BASE_URL}/virtual-wallet/wallet", timeout=10)
        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            wallet = response.json()
            print(f"✓ 虚拟钱包API正常")
            print(f"  - 余额: {wallet.get('balance')}")
            print(f"  - 积分: {wallet.get('points', 'N/A')}")
            print(f"  - 等级: {wallet.get('level', 'N/A')}")
        elif response.status_code == 401:
            print("⚠ 需要登录才能访问钱包信息")
        else:
            print(f"✗ 虚拟钱包API返回: {response.text[:100]}")
    except Exception as e:
        print(f"✗ 虚拟钱包API调用失败: {e}")
    
    # 4. 测试用户等级信息（需要登录）
    print("\n[4/5] 测试获取用户等级信息...")
    try:
        response = requests.get(f"{BASE_URL}/level/info", timeout=10)
        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            info = response.json()
            print(f"✓ 用户等级信息API正常")
            print(f"  - 当前等级: {info.get('levelName')}")
            print(f"  - 总积分: {info.get('totalPoints')}")
            print(f"  - 可用积分: {info.get('availablePoints')}")
        elif response.status_code == 401:
            print("⚠ 需要登录才能获取等级信息")
        else:
            print(f"✗ 用户等级信息API返回: {response.text[:100]}")
    except Exception as e:
        print(f"✗ 用户等级信息API调用失败: {e}")
    
    # 5. 测试分页商品列表
    print("\n[5/5] 测试分页获取商品...")
    try:
        response = requests.get(f"{BASE_URL}/rewards/list/page?page=0&size=5", timeout=10)
        if response.status_code == 200:
            page_data = response.json()
            print(f"✓ 分页商品API正常")
            print(f"  - 总数量: {page_data.get('totalElements')}")
            print(f"  - 当前页: {page_data.get('number')}")
            print(f"  - 每页大小: {page_data.get('size')}")
        else:
            print(f"✗ 分页商品API返回状态码: {response.status_code}")
    except Exception as e:
        print(f"✗ 分页商品API调用失败: {e}")
    
    print("\n" + "=" * 60)
    print("API测试完成")
    print("=" * 60)

if __name__ == '__main__':
    test_level_api()
