package com.sandvik.mysandvik.domain.home

import com.sandvik.mysandvik.domain.account.Account

interface HomeRepository {
    suspend fun summaryFor(account: Account): HomeSummary
}
