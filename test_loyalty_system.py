#!/usr/bin/env python3
"""
等级权益系统功能验证脚本
测试LoyaltyProgram页面的核心功能
"""

from playwright.sync_api import sync_playwright
import sys

def test_loyalty_system():
    """测试等级权益系统"""
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=False)
        page = browser.new_page(viewport={'width': 1280, 'height': 800})
        
        try:
            print("=" * 60)
            print("开始测试等级权益系统")
            print("=" * 60)
            
            # 1. 访问登录页面
            print("\n[1/6] 访问登录页面...")
            page.goto('http://localhost:5173/login')
            page.wait_for_load_state('networkidle')
            
            # 检查页面是否加载成功
            if page.locator('text=登录').count() > 0:
                print("✓ 登录页面加载成功")
            else:
                print("✗ 登录页面加载失败")
                return False
            
            # 2. 执行登录
            print("\n[2/6] 执行登录...")
            # 尝试使用测试账号登录
            try:
                page.fill('input[type="text"]', 'test')
                page.fill('input[type="password"]', '123456')
                page.click('button:has-text("登录")')
                page.wait_for_timeout(2000)
                print("✓ 登录操作完成")
            except Exception as e:
                print(f"⚠ 登录操作可能失败: {e}")
                print("  继续测试...")
            
            # 3. 访问等级权益页面
            print("\n[3/6] 访问等级权益页面...")
            page.goto('http://localhost:5173/loyalty')
            page.wait_for_load_state('networkidle')
            page.wait_for_timeout(2000)
            
            # 截图保存
            page.screenshot(path='d:\\Java项目\\zhinenglajifenleizhushousheji\\test_screenshots\\loyalty_page.png', full_page=True)
            print("✓ 等级权益页面已截图")
            
            # 4. 验证页面元素
            print("\n[4/6] 验证页面元素...")
            
            # 检查关键元素
            checks = {
                '绿色积分权益标题': page.locator('text=绿色积分权益').count() > 0,
                '可用环保积分': page.locator('text=可用环保积分').count() > 0,
                '累计获得': page.locator('text=累计获得').count() > 0,
                '当前等级': page.locator('text=当前等级').count() > 0,
                '等级权益区域': page.locator('text=等级权益').count() > 0,
                '权益商城区域': page.locator('text=权益商城').count() > 0,
            }
            
            for name, result in checks.items():
                status = "✓" if result else "✗"
                print(f"  {status} {name}")
            
            all_passed = all(checks.values())
            
            # 5. 验证等级显示
            print("\n[5/6] 验证等级系统...")
            try:
                # 获取等级信息
                level_text = page.locator('.level-badge-large').inner_text()
                print(f"  当前等级: {level_text}")
                
                # 获取积分信息
                points_text = page.locator('.assets-value').inner_text()
                print(f"  可用积分: {points_text}")
                
                # 检查等级卡片
                level_cards = page.locator('.level-card-mini').count()
                print(f"  等级卡片数量: {level_cards}")
                
                if level_cards >= 5:
                    print("✓ 等级系统显示正常")
                else:
                    print("⚠ 等级卡片数量较少，可能数据未加载")
                    
            except Exception as e:
                print(f"⚠ 获取等级信息失败: {e}")
            
            # 6. 验证商品列表
            print("\n[6/6] 验证权益商品...")
            try:
                reward_cards = page.locator('.reward-card').count()
                print(f"  商品卡片数量: {reward_cards}")
                
                if reward_cards > 0:
                    print("✓ 商品列表加载成功")
                    
                    # 检查第一个商品
                    first_reward = page.locator('.reward-card').first
                    reward_name = first_reward.locator('.reward-name').inner_text()
                    reward_points = first_reward.locator('.point-cost').inner_text()
                    print(f"  第一个商品: {reward_name} - {reward_points}")
                    
                    # 检查等级限制标签
                    level_tags = page.locator('.level-tag').count()
                    print(f"  带等级限制的商品: {level_tags}")
                    
                else:
                    print("⚠ 商品列表为空")
                    
            except Exception as e:
                print(f"⚠ 获取商品信息失败: {e}")
            
            # 最终截图
            page.screenshot(path='d:\\Java项目\\zhinenglajifenleizhushousheji\\test_screenshots\\loyalty_final.png', full_page=True)
            
            print("\n" + "=" * 60)
            if all_passed:
                print("测试结果: ✓ 等级权益系统功能正常")
            else:
                print("测试结果: ⚠ 部分功能可能需要检查")
            print("=" * 60)
            
            browser.close()
            return all_passed
            
        except Exception as e:
            print(f"\n✗ 测试过程中出现错误: {e}")
            page.screenshot(path='d:\\Java项目\\zhinenglajifenleizhushousheji\\test_screenshots\\error.png', full_page=True)
            browser.close()
            return False

if __name__ == '__main__':
    success = test_loyalty_system()
    sys.exit(0 if success else 1)
