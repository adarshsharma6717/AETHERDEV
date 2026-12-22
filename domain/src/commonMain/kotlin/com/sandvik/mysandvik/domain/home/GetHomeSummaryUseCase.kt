package com.sandvik.mysandvik.domain.home

import com.sandvik.mysandvik.domain.account.Account

class GetHomeSummaryUseCase(private val home: HomeRepository) {
    suspend operator fun invoke(account: Account): HomeSummary = home.summaryFor(account)
}
