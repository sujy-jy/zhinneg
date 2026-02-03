package com.atguigu.zhinenglajifenleizhushousheji.service;

import com.atguigu.zhinenglajifenleizhushousheji.entity.VirtualWallet;
import com.atguigu.zhinenglajifenleizhushousheji.repository.VirtualWalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VirtualWalletServiceTest {

    @Mock
    private VirtualWalletRepository virtualWalletRepository;

    @InjectMocks
    private VirtualWalletService virtualWalletService;

    private Long userId = 1L;

    @Test
    public void testGetOrCreateWallet_Existing() {
        VirtualWallet wallet = new VirtualWallet(userId);
        wallet.setBalance(500);
        when(virtualWalletRepository.findByUserId(userId)).thenReturn(Optional.of(wallet));

        VirtualWallet result = virtualWalletService.getOrCreateWallet(userId);
        assertNotNull(result);
        assertEquals(500, result.getBalance());
        verify(virtualWalletRepository, never()).save(any());
    }

    @Test
    public void testGetOrCreateWallet_New() {
        when(virtualWalletRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(virtualWalletRepository.save(any(VirtualWallet.class))).thenAnswer(i -> i.getArguments()[0]);

        VirtualWallet result = virtualWalletService.getOrCreateWallet(userId);
        assertNotNull(result);
        assertEquals(1000, result.getBalance()); // default is 1000
        verify(virtualWalletRepository).save(any(VirtualWallet.class));
    }

    @Test
    public void testDeductBalance_Success() {
        when(virtualWalletRepository.deductBalance(userId, 100)).thenReturn(1);
        boolean result = virtualWalletService.deductBalance(userId, 100);
        assertTrue(result);
    }

    @Test
    public void testDeductBalance_Fail() {
        when(virtualWalletRepository.deductBalance(userId, 100)).thenReturn(0);
        boolean result = virtualWalletService.deductBalance(userId, 100);
        assertFalse(result);
    }
}
