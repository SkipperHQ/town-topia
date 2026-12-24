package com.alex.test.entity.merchant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MerchantSavedDealTest {

    private static final MerchantWares.Deal REPRICED = new MerchantWares.Deal(3, 9);

    @Test
    void aSavedLotAndPriceAreKept() {
        assertEquals(new MerchantWares.Deal(8, 2), MerchantWares.savedDeal(true, 8, 2, () -> REPRICED));
    }

    @Test
    void anOlderSaveIsPricedAgain() {
        assertEquals(REPRICED, MerchantWares.savedDeal(false, 8, 2, () -> REPRICED));
    }

    @Test
    void valuesNoWareCanHaveArePricedAgain() {
        assertEquals(REPRICED, MerchantWares.savedDeal(true, 0, 2, () -> REPRICED));
        assertEquals(REPRICED, MerchantWares.savedDeal(true, 8, 0, () -> REPRICED));
        assertEquals(REPRICED, MerchantWares.savedDeal(true, 500, 2, () -> REPRICED));
    }
}
