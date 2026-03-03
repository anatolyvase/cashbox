package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class DetailsPageRequest(
    @SerialName("bets_sum")
    val betsSum: String = "",
    @SerialName("date_end")
    val end: String,
    @SerialName("date_start")
    val start: String,
    @SerialName("game_id")
    val gameId: String = "",
    val page: Int = 1,
    @SerialName("payout_sum")
    val payout: String = "",
    @SerialName("per_page")
    val perPage: Int = 10,
    @SerialName("receipt_id")
    val receiptId: String = "",
    val status: String = ""
)

@Serializable
data class StatisticsDetailsPage(
    @SerialName("agr")
    val receipts: List<ReceiptsAggregation>,
    @SerialName("agr_tbl")
    val tables: List<TablesAggregation>
)


@Serializable
data class ReceiptsAggregation(
    @SerialName("sum_payout_all")
    val sumPayoutAll: String,
    @SerialName("sum_payout_all_num")
    val sumPayoutAllNum: String,
    @SerialName("sum_bets_all")
    val sumBetsAll: String,
    @SerialName("sum_bets_all_num")
    val sumBetsAllNum: String,
    @SerialName("balance")
    val balance: String,
    @SerialName("balance_num")
    val balanceNum: String,
    @SerialName("sum_payout_all_pend")
    val sumPayoutAllPend: String,
    @SerialName("sum_payout_all_pend_num")
    val sumPayoutAllPendNum: String,
    @SerialName("receipts_cnt")
    val receiptsCnt: String,
    @SerialName("receipts_cnt_rej")
    val receiptsCntRej: String,
)

@Serializable
data class TablesAggregation(
    @SerialName("in_wallet")
    val inWallet: String,
    @SerialName("in_cashier")
    val inCashier: String,
    @SerialName("in_bonus")
    val inBonus: String,
    @SerialName("out")
    val out: String,
    @SerialName("in_wallet_formatted")
    val inWalletFormatted: String,
    @SerialName("in_cashier_formatted")
    val inCashierFormatted: String,
    @SerialName("in_bonus_formatted")
    val inBonusFormatted: String,
    @SerialName("out_formatted")
    val outFormatted: String,
    @SerialName("tbl_balance")
    val tblBalance: String,
    @SerialName("balance_all")
    val balanceAll: String,
)