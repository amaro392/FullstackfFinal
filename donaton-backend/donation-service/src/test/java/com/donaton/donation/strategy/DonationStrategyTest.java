package com.donaton.donation.strategy;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DonationStrategyTest {

    @Test
    void individualStrategy_deberiaRetornarMensajeCorrecto() {
        DonationStrategy strategy = new IndividualDonationStrategy();
        assertEquals("Procesando donación individual", strategy.processDonation());
    }

    @Test
    void corporateStrategy_deberiaRetornarMensajeCorrecto() {
        DonationStrategy strategy = new CorporateDonationStrategy();
        assertEquals("Procesando donación corporativa", strategy.processDonation());
    }
}