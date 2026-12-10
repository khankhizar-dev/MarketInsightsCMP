package com.example.market.core.common

/** Injectable time source keeps domain logic deterministic in tests. */
interface EpochClock { fun nowMillis(): Long }
