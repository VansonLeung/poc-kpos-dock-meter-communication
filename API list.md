API列表

應用簽到
POST/v2/pos/sign

開發者使用該接口向KPOS進行簽到，獲取KPOS的工作密鑰。工作密鑰會在KPOS結算簽退後失效,失效後需要重新獲取。

使用場景：應用程式在向 KPOS 發出任何交易請求之前，必須先執行應用簽到，獲取工作密鑰，才能進一步於 KPOS 進行 API 溝通。

請求頭信息
timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr Long REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
appId String (1,32) REQUIRED
開發者應用ID

appSecret String (1,64) REQUIRED
開發者應用密鑰

actionCallbackUrl String (1,256)
Kisok模式下終端操作回調地址（Kiosk模式下必填）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

platformPublicKey String (1,2048) REQUIRED
平台工作公鑰

appPrivateKey String (1,2048) REQUIRED
應用工作私鑰

message String
錯誤信息（當應答碼非10000時返回）



請求示例

POST http://10.0.0.114:18080/v2/pos/sign

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298"
}
Copy to clipboardErrorCopied
Body
{
    "appId":"20xxxxxxxxxxxxxx",
    "appSecret":"3nexzW7klObmTW5dl5Z8weuBxxxxxxxxxxxxxxxxxx"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {
        "platformPublicKey": "eyJhbGciOiJSUzI1N******************************************************ZVnQ",
        "appPrivateKey": "eyJhbGciOiJSUzI1N******************************************************ZVnQ"
    }
}























標準交易操作
消費交易

POST/v2/pos/sales

開發者使用該接口向KPOS發起消費請求，喚起KPOS收銀界面。喚起收銀界面後需要客人進行刷卡或掃碼支付，KPOS交易默認超時時間為65秒，如在65秒後沒有收到異步通知，可以調用查詢接口進行查詢。

使用場景：商戶通過調用此接口，啟動 KPOS 的收款流程，向顧客進行收款動作。

請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

memberCode String (1,32)
會員編號

description String (1,128)
商品描述

payAmount String (12) REQUIRED
支付金額，格式000000000100，單位：最小貨幣單位

tipsAmount String (12) REQUIRED
小費金額，格式000000000100，單位：最小貨幣單位

paymentType Long
支付類型（1：卡類，2：二維碼正掃，3：二維碼反掃，4: 八達通，5: 八達通二維碼正掃，6：Payme正掃，7：Payme反掃, 8: FPS 正掃）

payCurrency String (1,4) REQUIRED
支付貨幣代碼，當前僅支持344（HKD）

callbackUrl String (1,256)
支付回調鏈接，有上送該字段則KPOS會在支付成功後回調該鏈接通知支付信息

qrCodeContent String (1,256)
支付渠道二維碼串碼 (Kiosk模式下發起反掃交易時必填)

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

hideRetryButton Boolean
是否隐藏交易結果頁面的重试按钮

remark String (1,256)
商戶自定義信息（此字段會在其商戶日結、月結結算報表中出現）

discountAmount String (12)
優惠金額，格式000000000100，單位：最小貨幣單位（僅KPayPOS設備前台應用可使用）

discountDescription String (1,128)
優惠說明（僅KPayPOS設備前台應用可使用）

frontCamera Boolean
使用前置攝像頭（當支付類型為二維碼反掃,frontCamera為true則自動使用前置攝像頭）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/sales

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxx1",
    "payAmount":"000000000100",
    "tipsAmount":"000000000000",
    "payCurrency": "344",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied






















撤銷交易

POST/v2/pos/sales/cancel

開發者使用該接口向KPOS發起消費撤銷請求，喚起KPOS進入撤銷流程。

使用場景：商戶已經完成了一筆收款，但是發現操作有誤，希望撤銷這筆收款時，可以調用這個接口去撤銷該筆已經完成的交易。

注意：

只有當日未進行結算的交易，才可以進行撤銷。一旦該筆交易已經進行結算，則無法撤銷，需要使用退款流程。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

originOutTradeNo String (1,32) REQUIRED
原交易商戶訂單號（即:消費交易時上送的outTradeNo）

callbackUrl String (1,256)
撤銷回調鏈接，有上送該字段則KPOS會在撤銷成功後回調該鏈接通知交易信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

managerPassword String
管理員密碼，撤銷交易允許傳遞管理員密碼以此跳過終端中的管理員密碼校驗流程（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/sales/cancel

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxxx2",
    "originOutTradeNo":"20xxxxxxxxxxxxx1",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied
管理員密碼加密
const publicKey = forge.pki.publicKeyFromPem(pubKey);
const encryptedText = forge.util.encode64(
    publicKey.encrypt(data, 'RSAES-PKCS1-V1_5', {
        md: forge.md.sha1.create(),
        mgf: forge.mgf.mgf1.create(forge.md.sha1.create())
}),);
Copy to clipboardErrorCopied




















交易退款

POST/v2/pos/sales/refund

開發者使用該接口向KPOS發起交易退款請求，喚起KPOS進入退款流程。

使用場景：商戶已經完成了一筆收款，並且該筆收款已經進入結算階段。後續顧客返回店內要求退款時，商戶可以調用這個接口去進行退款交易。

注意：

只有已經進入結算階段的交易，才可以進行退款。如交易尚未結算，應使用撤銷流程。
所有退款均遵從“原路返還“的原則，即退回的款項會經原來交易的支付方法返回給顧客。
根據不同的支付方法，款項退回到顧客賬戶的時間從即時到數天不等，視乎支付方法的處理時間。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

refundType Long REQUIRED
退款類型(1：卡類，2：二維碼)

transactionNo String (1,32)
KPay商戶訂單號（二維碼類消費交易返回，退款類型為 二維碼類 時必填）

refNo String (1,32)
KPay商戶交易參考號（卡類消交易返回，退款類型為 卡類 時必填）

commitTime Long
原消費交易提交時間（UTC時間戳，精確到毫秒，退款類型為 卡類 時必填）

callbackUrl String (1,256)
回調鏈接，有上送該字段則KPOS會在退款成功後回調該鏈接通知交易信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

managerPassword String REQUIRED
管理員密碼（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

refundAmount String (12)
退款金額，格式000000000100，單位：最小貨幣單位

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/sales/refund

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxxx2",
    "refundType":1,
    "refundAmount":"000000000100",
    "transactionNo":"",
    "refNo ":"516103263184",
    "commitTime ":"1749557640956",
    "managerPassword":"NbWENhhGF7gn2/fhFitkYYvq9+9kEOueP7xebglfMRaW7iGHMEPk4fIdxBCinFwMFQBB+/dLLY3Z9T3fIrRyDQGOpY2VqwyBFfm4Op5rU4kfvLwzPxNvE6xQ1QRvSnS4VFerttXoVTdpsKi6fdhY+Xiu4eDKDjwcTJuQTaZeGrot7w9WecW8TgD9Geeet+3/mDfRRp1Bmwt/4xaUYYZieytJsLyGINvz6fLERxFwN3PGbihnIDGmYZYwb1CyFeYy7DSR4g8Ztg4jwhYuqr2eEOr4GTeHKBc3UEORKJAoVI1ql1y3bgaMNG8QSKU1wSRcXggXDwLuK6i154FkBJtcxA=",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied
管理員密碼加密
const publicKey = forge.pki.publicKeyFromPem(pubKey);
const encryptedText = forge.util.encode64(
    publicKey.encrypt(data, 'RSAES-PKCS1-V1_5', {
        md: forge.md.sha1.create(),
        mgf: forge.mgf.mgf1.create(forge.md.sha1.create())
}),);
Copy to clipboardErrorCopied

















關閉交易

POST/v2/pos/sales/close

開發者使用該接口向KPOS發起消費關閉請求，喚起KPOS取消當前交易。

使用場景：KPOS 再同一時間段內，只能處理一筆交易，無法進行多筆交易並行操作。如果顧客沒有在指定時間內完成授權動作，或者顧客已經離開現場，則開發者可以通過發起關閉交易，去取消目前進行中的一筆交易，讓 KPOS 可以回覆候命狀態繼續處理其他交易。

請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/sales/close

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxxx2"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied















查詢交易

GET/v2/pos/query

開發者使用該接口向KPOS發起消費查詢請求，查詢交易信息。

使用場景：當開發者對交易狀態存疑，或者在指定時間內沒有收到交易狀態的回調信息時，應通過這個接口主動向KPOS 查詢交易的最新狀態。

注意：

由於交易回調有可能因為任何原因導致回調失敗，故第三方系統必須具備主動查詢交易狀態的邏輯。如果第三方系統完全依靠回調機制來判斷交易狀態，沒有執行主動查詢的話，將未能通過KPay的上線測試要求。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號

remote Boolean
是否查詢雲端數據（僅限二維碼類交易，且支付結果為 超时、待處理、處理失敗 的交易。remote為true時，查詢結果通過callbackUrl返回）

includeReceipt Boolean
是否返回KPay小票數據

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

outTradeNO String (1,32) REQUIRED
商戶訂單號

transactionNo String (1,32) REQUIRED
KPay商戶訂單號（二維碼類和八達通交易返回）

refNo String (1,32) REQUIRED
KPay商戶交易參考號（卡類交易返回）

description String (1,128)
商品描述

payAmount String (12) REQUIRED
⽀付⾦額，格式000000000100，單位：最小貨幣單位

tipsAmount String (12)
小費金額，格式000000000100，單位：最小貨幣單位

payCurrency String (1,4) REQUIRED
支付貨幣代碼，當前僅支持344（HKD）

memberCode String (1,32)
會員編號

reason String (1,128)
交易失敗原因

payMethod Long REQUIRED
支付方式（1：Visa，2：Mastercard，3：中國銀聯，4：微信，5：支付寶，6：American Express，7：Diners Club，8：JCB，9：銀聯雲閃付，11：八達通，12：Payme，14：FPS）

transactionType Long REQUIRED
交易類型（1：消費，2：退貨，3：冲正，4：預授權，5：預授權完成，6：消費撤銷，7：小費調整，8：小費撤銷，9：預授權撤銷，10：預授權完成撤銷，11：預授權调整）

payResult Integer REQUIRED
支付結果（-1：超时，1：待處理，2：處理成功，3：處理失敗，4：已退貨，5：已撤銷，6：交易取消）

needSignature Boolean
小票是否需要簽名

remark String (1,256)
商戶自定義信息

discountAmount String (12)
優惠金額，格式000000000100，單位：最小貨幣單位

discountDescription String (1,128)
優惠說明

orderAmount String (12)
訂單金額(payAmount+tipsAmount+discountAmount)，格式000000000100，單位：最小貨幣單位

kpayOutTradeNo String (20)
KPay商戶訂單號

以下為KPay小票數據，僅 includeReceipt 為true時返回

kpayMerchantNo String REQUIRED
KPay商戶號（15位）

kpayMerchantNameZH String (1,36) REQUIRED
KPay商戶門店中文名

kpayMerchantNameEN String (1,100) REQUIRED
KPay商戶門店英文名

kpayMerchantAddress String (1,100) REQUIRED
KPay商戶門店地址

cardNo String (1,19)
銀行卡號（已脫敏）/ 八達通卡號

cardInputCode String (1)
卡數據獲取方式（S:刷卡，I:插卡，C:拍卡，F:芯片降級交易，M:手動輸入）

batchNo String (6)
KPay批次號

traceNo String (6)
KPay流水號

orgTraceNo String (6)
KPay原交易流水號

orgTransactionNo String (1,32)
KPay原商戶訂單號（二維碼類交易返回）

kpayMemberNo String (1,32)
KPay會員編號

authCode String (1,16)
授權碼 (銀行卡類交易返回)

paymentId String (1,32)
支付機構交易號（二維碼類交易返回）

commitTime Long
交易提交時間（UTC時間戳，精確到毫秒）

aid String (1,32)
卡應用ID (卡類EMV交易時返回)

aidLabel String (1,32)
卡應用名稱 (卡類EMV交易時返回)

pinVerified String (1,32)
是否脫機PIN驗證通過（當cardInputCode為 I 時，此字段才有效）

oemRefNo String (1,32)
八達通交易參考號（僅八達通交易時返回）

balance String (1,16)
八達通卡餘額（僅八達通卡交易且有餘額時返回）

tc String (1,32)
卡交易應用密文（TC）（僅卡類EMV交易時返回）

appVersion String (1,16)
KPay POS 版本號

terminalType String (1,16)
設備型號

deviceID String (12)
設備唯一編號

receiptNoSignatureZH String
交易小票免簽名提示語（繁中）

receiptNoSignatureEN String
交易小票免簽名提示語（英文）

receiptSignatureZH String
交易小票簽名提示語（繁中）

receiptSignatureEN String
交易小票簽名提示語（英文）

receiptSignatureConfirmZH String
交易小票入賬確認提示語（繁中）

receiptSignatureConfirmEN String
交易小票入賬確認提示語（英文）

receiptDisclaimersZH String
交易小票免責提示語（英文）

receiptDisclaimersEN String
交易小票免責提示語（英文）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

GET http://10.0.0.114:18080/v2/pos/query?outTradeNo=20xxxxxxxxxxxxx2

Headers
{
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {
        "outTradeNO": "20xxxxxxxxxxxxx2",
        "transactionNo": "20xxxxxxxxxxxxxxxx",
        "description": "",
        "memberCode":"",
        "reason":"",
        "payAmount": "000000000100",
        "tipsAmount": "000000000000",
        "payCurrency": "344",
        "payMethod": 1,
        "transactionType": 6,
        "payResult": 2
    }
}
Copy to clipboardErrorCopied
















小費操作
小費調整

POST/v2/pos/tip/adjustment

開發者使用該接口向KPOS發起小費調整請求，對原交易進行小費追加操作。

使用場景：小費調整是一個比較特殊的使用場景。當顧客完成支付之後，商戶可以在獲得顧客的簽名同意後，追加一筆小費到原來的交易中。

注意：

發起小費調整後，商戶必須需要提供一張簽名小票，讓顧客簽名作實。日後如果交易發生爭議，而商戶未能提供顧客簽名證明，商戶會承受對應的拒付風險。
小費調整金額受原交易金額限制。一般而言，小費調整金額不能超過原交易金額的 20%。
並非所有商戶都允許進行小費調整，在使用小費調整功能之前，商戶應向 KPay 查詢是否已經開通小費調整功能。
只有尚未結算的交易才能進行追加小費。已經結算的交易一律不再接受追加小費。
只有部分卡類交易可以進行小費調整。其他支付方法不支持小費調整。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

originOutTradeNo String (1,32) REQUIRED
原交易商戶訂單號（即:消費交易時上送的outTradeNo）

tipsAmount String (12)REQUIRED
小費金額，格式000000000100，單位：最小貨幣單位

callbackUrl String (1,256)
交易回調鏈接，有上送該字段則KPOS會在小費調整成功後回調該鏈接通知交易信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/tip/adjustment

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxxx2",
    "originOutTradeNo":"20xxxxxxxxxxxxx1",
    "tipsAmount":"000000000100",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied











小費調整撤銷

POST/v2/pos/tip/adjustment/cancel

開發者使用該接口向KPOS發起小費調整撤銷請求，進入小費調整撤銷流程。

使用場景：如果商戶發現之前追加的小費調整過程出現錯誤，或者顧客要求取消追加小費，則商戶可以通過此接口，對已有的小費調整交易進行撤銷。

注意：

只有尚未結算的小費調整交易才能進行撤銷。已經結算的交易則必須進行退款處理
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

originOutTradeNo String (1,32) REQUIRED
原交易商戶訂單號（即:進行小費調整時上送的outTradeNo）

callbackUrl String (1,256)
小費調整撤銷回調鏈接，有上送該字段則KPOS會在撤銷成功後回調該鏈接通知交易信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

managerPassword String
管理員密碼，小費調整撤銷交易允許傳遞管理員密碼以此跳過終端中的管理員密碼校驗流程（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/tip/adjustment/cancel

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxxx2",
    "originOutTradeNo":"20xxxxxxxxxxxxx1",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied
管理員密碼加密
const publicKey = forge.pki.publicKeyFromPem(pubKey);
const encryptedText = forge.util.encode64(
    publicKey.encrypt(data, 'RSAES-PKCS1-V1_5', {
        md: forge.md.sha1.create(),
        mgf: forge.mgf.mgf1.create(forge.md.sha1.create())
}),);
Copy to clipboardErrorCopied

















預授權操作
簡介

預授權是一種「先鎖定（保留）客戶信用卡上某一金額，但尚未真正入帳」的動作。它的目的：

確認這張卡有效，並且額度足夠。
保障商戶未來可以在允許時間內真正扣款（“預授權完成”）。
避免一開始就收取多或不確定的最終金額，降低退款或爭議處理成本。
可以把它想像成「訂房押金」或「出租汽車的保証金」：錢還沒真正轉給商戶，只是卡上那部分額度被暫時凍結。

預授權完整流程

1.發起預授權請求去鎖定顧客信用卡中的消費額度。

2.視情況進“預授權追加”（增加鎖定額度）。

3.確認最終扣款金額後，呼叫“預授權完成” 去執行扣款。

4.如需撤回：

在尚未執行 “預售權完成” 之前，可以呼叫 “預售權撤銷”。
如已執行 “預售權完成”，可以呼叫 “預售權完成撤銷”。
注意：

如果在一段內時間沒有進行“預授權完成”操作的話，則發起的預授權會被自動撤銷，商戶將無法利用該預授權進行扣款。

預授權的有效期預設為29天，但會視乎商戶 MCC 和發卡銀行的設定而有差異。

目前如果想延长预授权有效期，商戶應撤銷原有的預授權請求，再重新發起一筆新的預授權請求。

商戶可以選擇扣取任何低於鎖定額度的金額數。

一次預授權只能執行一次扣款機會，如實際扣款金額低於鎖定額度，未使用的額度會自動釋放。

發起預授權

POST/v2/pos/preauth

開發者使用該接口向KPOS發起預授權請求，喚起KPOS收銀界面。喚起收銀界面後需要客人進行刷卡支付，KPOS交易默認超時時間為65秒，如在65秒後沒有收到異步通知，可以調用查詢接口進行查詢。

使用場景：商戶希望在顧客的信用卡中預先鎖定預期的消費額度，確保顧客在實際扣款時有足夠額度支付。

注意：

只有尚未結算的小費調整交易才能進行撤銷。已經結算的交易則必須進行退款處理
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

description String (1,128)
商品描述

payAmount String (12) REQUIRED
支付金額，格式000000000100，單位：最小貨幣單位

payCurrency String (1,4) REQUIRED
支付貨幣代碼，當前僅支持344（HKD）

callbackUrl String (1,256)
支付回調鏈接，有上送該字段則KPOS會在支付成功後回調該鏈接通知支付信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

remark String (1,256)
商戶自定義信息（此字段會在其商戶日結、月結結算報表中出現）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/preauth

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxx1",
    "payAmount":"000000000100",
    "includeReceipt": true,
    "payCurrency": "344",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied













預授權追加

POST/v2/pos/preauth/adjustment

開發者使用該接口向KPOS發起預授權追加請求，喚起KPOS收銀界面。喚起收銀界面，輸入追加金額後需要客人進行刷卡支付，KPOS交易默認超時時間為65秒，如在65秒後沒有收到異步通知，可以調用查詢接口進行查詢。

使用場景：商戶希望能夠增加鎖定的額度。

注意：

预授权追加只能用於增加鎖定的額度，如果要扣減，實際進行扣款時，可以選擇
如果想对预授权减少金额，那么应该在【预授权完成】时输入比原单少的金额来处理
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

refNo String (1,32)
KPay商戶交易參考號（必填）

commitTime Long
原消費交易提交時間（UTC時間戳，精確到毫秒，必填）

adjustAmount String (12) REQUIRED
預授權追加金額，格式000000000100，單位：最小貨幣單位

callbackUrl String (1,256)
支付回調鏈接，有上送該字段則KPOS會在支付成功後回調該鏈接通知支付信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/preauth/adjustment

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxx1",
    "originOutTradeNo":"20xxxxxxxxxxxx1",
    "payAmount":"000000000100",
    "includeReceipt": true,
    "payCurrency": "344",
    "refNo": "516103263184",
    "commitTime": 1654652134298,
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied
















預授權撤銷

POST/v2/pos/preauth/cancel

開發者使用該接口向KPOS發起預授權請求，喚起KPOS收銀界面。喚起KPOS進入預授權撤銷流程。

使用場景：商戶希望能夠取消之前鎖定的額度。

注意：

預授權撤銷只能對尚未通過 “預授權完成” 來進行實際扣款的交易進行撤銷。如果已經通過“預授權完成”來執行扣款，則該預授權就無法再作註銷，商戶應通過“預售權完成撤銷”來撤銷有關的扣款動作。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

refNo String (1,32)
KPay商戶交易參考號（必填）

commitTime Long
原消費交易提交時間（UTC時間戳，精確到毫秒，必填）

callbackUrl String (1,256)
支付回調鏈接，有上送該字段則KPOS會在支付成功後回調該鏈接通知支付信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

managerPassword String REQUIRED
管理員密碼，必填（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/preauth/cancel

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxx1",
    "originOutTradeNo":"20xxxxxxxxxxxx1",
    "payAmount":"000000000100",
    "includeReceipt": true,
    "payCurrency": "344",
    "refNo": "516103263184",
    "commitTime": 1654652134298,
    "managerPassword":"NbWENhhGF7gn2/fhFitkYYvq9+9kEOueP7xebglfMRaW7iGHMEPk4fIdxBCinFwMFQBB+/dLLY3Z9T3fIrRyDQGOpY2VqwyBFfm4Op5rU4kfvLwzPxNvE6xQ1QRvSnS4VFerttXoVTdpsKi6fdhY+Xiu4eDKDjwcTJuQTaZeGrot7w9WecW8TgD9Geeet+3/mDfRRp1Bmwt/4xaUYYZieytJsLyGINvz6fLERxFwN3PGbihnIDGmYZYwb1CyFeYy7DSR4g8Ztg4jwhYuqr2eEOr4GTeHKBc3UEORKJAoVI1ql1y3bgaMNG8QSKU1wSRcXggXDwLuK6i154FkBJtcxA=",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied



















預授權完成

POST/v2/pos/preauth/complete

開發者使用該接口向KPOS發起預授權請求，喚起KPOS收銀界面。喚起KPOS進入預授權完成流程。

使用場景：商戶已經確定顧客的最終消費額，可以通過“預授權完成”來執行扣款。

注意：

商戶可以選擇扣取任何低於鎖定額度的金額數。
一次預授權只能執行一次扣款機會，如實際扣款金額低於鎖定額度，未使用的額度會自動釋放。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

refNo String (1,32)
KPay商戶交易參考號（必填）

commitTime Long
原消費交易提交時間（UTC時間戳，精確到毫秒，必填）

completeAmount String (12) REQUIRED
預授權完成金額，格式000000000100，單位：最小貨幣單位

callbackUrl String (1,256)
支付回調鏈接，有上送該字段則KPOS會在支付成功後回調該鏈接通知支付信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

managerPassword String REQUIRED
管理員密碼，必填（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/preauth/complete

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxx1",
    "originOutTradeNo":"20xxxxxxxxxxxx1",
    "payAmount":"000000000100",
    "includeReceipt": true,
    "payCurrency": "344",
    "refNo": "516103263184",
    "commitTime": 1654652134298,
    "managerPassword":"NbWENhhGF7gn2/fhFitkYYvq9+9kEOueP7xebglfMRaW7iGHMEPk4fIdxBCinFwMFQBB+/dLLY3Z9T3fIrRyDQGOpY2VqwyBFfm4Op5rU4kfvLwzPxNvE6xQ1QRvSnS4VFerttXoVTdpsKi6fdhY+Xiu4eDKDjwcTJuQTaZeGrot7w9WecW8TgD9Geeet+3/mDfRRp1Bmwt/4xaUYYZieytJsLyGINvz6fLERxFwN3PGbihnIDGmYZYwb1CyFeYy7DSR4g8Ztg4jwhYuqr2eEOr4GTeHKBc3UEORKJAoVI1ql1y3bgaMNG8QSKU1wSRcXggXDwLuK6i154FkBJtcxA=",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied





















預授權完成撤銷

POST/v2/pos/preauth/complete/cancel

開發者使用該接口向KPOS發起預授權請求，喚起KPOS收銀界面。喚起KPOS進入預授權完成撤銷流程。

使用場景：商戶希望將經“預授權完成”執行的扣款金額退回給顧客。

請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

refNo String (1,32)
KPay商戶交易參考號（必填）

commitTime Long
原消費交易提交時間（UTC時間戳，精確到毫秒，必填）

callbackUrl String (1,256)
支付回調鏈接，有上送該字段則KPOS會在支付成功後回調該鏈接通知支付信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPay POS不打印本次交易小票）

managerPassword String REQUIRED
管理員密碼，必填（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據（當應答碼10000時可能返回）

message String
錯誤信息（當應答碼非10000時返回）

請求示例

POST http://10.0.0.114:18080/v2/pos/preauth/commplete/cancel

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNo":"20xxxxxxxxxxxx1",
    "originOutTradeNo":"20xxxxxxxxxxxx1",
    "payAmount":"000000000100",
    "includeReceipt": true,
    "payCurrency": "344",
    "refNo": "516103263184",
    "commitTime": 1654652134298,
    "managerPassword":"NbWENhhGF7gn2/fhFitkYYvq9+9kEOueP7xebglfMRaW7iGHMEPk4fIdxBCinFwMFQBB+/dLLY3Z9T3fIrRyDQGOpY2VqwyBFfm4Op5rU4kfvLwzPxNvE6xQ1QRvSnS4VFerttXoVTdpsKi6fdhY+Xiu4eDKDjwcTJuQTaZeGrot7w9WecW8TgD9Geeet+3/mDfRRp1Bmwt/4xaUYYZieytJsLyGINvz6fLERxFwN3PGbihnIDGmYZYwb1CyFeYy7DSR4g8Ztg4jwhYuqr2eEOr4GTeHKBc3UEORKJAoVI1ql1y3bgaMNG8QSKU1wSRcXggXDwLuK6i154FkBJtcxA=",
    "callbackUrl": "http://10.0.0.115:8080/callback"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "data": {}
}
Copy to clipboardErrorCopied




















交易回調
POSTcallbackUrl

開發者消費請求填寫了callbackUrl參數，則可以在KPOS支付、撤銷成功後收到異步通知，開發者需要處理完業務後響應KPOS指定數據。如沒有成功響應KPOS，KPOS會按照一定規則進行重試，重試次數達到3次後，不再通知。需要獲取交易結果，可以調用查詢接口進行查詢。

使用場景：當開發者發起一筆交易請求之後，應通過監聽回調 URL 來獲得交易結果。

注意：

基於網絡安全考慮，第三方系統必須對回調的資料進行驗證，包括簽名和資料有效性進行驗證，確保回調資料確實來自 KPOS
第三方系統不能假設一次請求只有一次回調。 基於網絡不穩定性原因，KPOS 會對相同交易進行回調重試，故第三方系統應該具備正確處理多次回調結果的能力。一般而言，我們建議第三方系統以最新的回調結果為準。
請求頭信息
signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
outTradeNO String (1,32) REQUIRED
商戶訂單號

transactionNo String (1,32) REQUIRED
KPay商戶訂單號（二維碼類和八達通交易返回）

refNo String (1,32) REQUIRED
KPay商戶交易參考號（卡類交易返回）

description String (1,128)
商品描述

payAmount String (12) REQUIRED
⽀付⾦額，格式000000000100，單位：最小貨幣單位

tipsAmount String (12) REQUIRED
小費金額，格式000000000100，單位：最小貨幣單位

payCurrency String (1,4) REQUIRED
支付貨幣代碼，當前僅支持344（HKD）

memberCode String (1,32)
會員編號

reason String (1,128)
交易失敗原因

payMethod Long REQUIRED
支付方式（1：Visa，2：Mastercard，3：中國銀聯，4：微信，5：支付寶，6：American Express，7：Diners Club，8：JCB，9：銀聯雲閃付，11：八達通，12：Payme，14：FPS）

transactionType Long REQUIRED
交易類型（1：消費，2：退貨，3：冲正，4：預授權，5：預授權完成，6：消費撤銷，7：小費調整，8：小費撤銷，9：預授權撤銷，10：預授權完成撤銷，11：預授權调整）

payResult Integer REQUIRED
支付結果（-1：超时，1：待處理，2：處理成功，3：處理失敗，4：已退貨，5：已撤銷，6：交易取消）

needSignature Boolean
小票是否需要簽名

remark String (1,256)
商戶自定義信息

discountAmount String (12)
優惠金額，格式000000000100，單位：最小貨幣單位

discountDescription String (1,128)
優惠說明

orderAmount String (12)
訂單金額(payAmount+tipsAmount+discountAmount)，格式000000000100，單位：最小貨幣單位

kpayOutTradeNo String (20)
KPay商戶訂單號

以下為KPay小票數據，僅 includeReceipt 為true時返回

kpayMerchantNo String REQUIRED
KPay商戶號（15位）

kpayMerchantNameZH String (1,36) REQUIRED
KPay商戶門店中文名

kpayMerchantNameEN String (1,100) REQUIRED
KPay商戶門店英文名

kpayMerchantAddress String (1,100) REQUIRED
KPay商戶門店地址

cardNo String (1,19)
銀行卡號（已脫敏）/ 八達通卡號

cardInputCode String (1)
卡數據獲取方式（S:刷卡，I:插卡，C:拍卡，F:芯片降級交易，M:手動輸入）

batchNo String (6)
KPay批次號

traceNo String (6)
KPay流水號

orgTraceNo String (6)
KPay原交易流水號

orgTransactionNo String (1,32)
KPay原商戶訂單號（二維碼類交易返回）

kpayMemberNo String (1,32)
KPay會員編號

authCode String (1,16)
授權碼 (銀行卡類交易返回)

paymentId String (1,32)
支付機構交易號（二維碼類交易返回）

commitTime Long
交易提交時間（UTC時間戳，精確到毫秒）

aid String (1,32)
卡應用ID (卡類EMV交易時返回)

aidLabel String (1,32)
卡應用名稱 (卡類EMV交易時返回)

pinVerified String (1,32)
是否脫機PIN驗證通過（當cardInputCode為 I 時，此字段才有效）

oemRefNo String (1,32)
八達通交易參考號（僅八達通交易時返回）

balance String (1,16)
八達通卡餘額（僅八達通卡交易且有餘額時返回）

tc String (1,32)
卡交易應用密文（TC）（僅卡類EMV交易時返回）

appVersion String (1,16)
KPay POS 版本號

terminalType String (1,16)
設備型號

deviceID String (12)
設備唯一編號

receiptNoSignatureZH String
交易小票免簽名提示語（繁中）

receiptNoSignatureEN String
交易小票免簽名提示語（英文）

receiptSignatureZH String
交易小票簽名提示語（繁中）

receiptSignatureEN String
交易小票簽名提示語（英文）

receiptSignatureConfirmZH String
交易小票入賬確認提示語（繁中）

receiptSignatureConfirmEN String
交易小票入賬確認提示語（英文）

receiptDisclaimersZH String
交易小票免責提示語（英文）

receiptDisclaimersEN String
交易小票免責提示語（英文）

響應數據
code Integer REQUIRED
應答碼

請求示例

POST http://10.0.0.xxx:xxxx/callbackUrl

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "outTradeNO": "20xxxxxxxxxxxxx2",
    "transactionNo": "20xxxxxxxxxxxxxxxx",
    "description": "",
    "memberCode":"",
    "reason":"",
    "payAmount": "000000000100",
    "tipsAmount": "000000000000",
    "payCurrency": "344",
    "payMethod": 1,
    "transactionType": 6,
    "payResult": 2
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000
}
Copy to clipboardErrorCopied



















結算&簽退
POST/v2/pos/settlement

開發者使用該接口向KPOS發起結算並簽退的操作。

使用場景：當商戶當天營業時間結束後，可以調用這個接口來進行結算。

注意：

調用結算接口後，當天的交易將全部作實。結算之後，所有交易將不能再有變更或調整。
商戶一天之內進行結算的次數不限。如有需要，可以進行多次結算。例如早晚交更時，可以通過結算來作實每更的交易。
即使沒有執行結算接口，KPOS 也會有一個預設的結算時間（一般為 00：00），到達此時間後，未結算的交易會自動進行結算。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
settlementReceipt Boolean REQUIRED
是否需要打印結算統計單（默認：true）

detailsReceipt Boolean REQUIRED
是否需要打印交易明細（默認：true）

autoSignIn Boolean REQUIRED
是否結算成功後自動簽到（默認：false）

響應數據
code Integer REQUIRED
應答碼

message String
響應信息

請求示例

POST http://10.0.0.114:18080/v2/pos/settlement

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "settlementReceipt ":true,
    "detailsReceipt  ":true,
    "autoSignIn  ":false
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000, "message": "結算完成，請重新簽到"
}
Copy to clipboardErrorCopied

















查询結算數據
GET/v2/pos/query/settlement

開發者使用該接口向KPOS發起請求，查詢卡機結算數據。

請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

請求數據
previousBatch Boolean
是否查詢上一個批次結算數據，默認查詢當前批次數據

響應數據
code Integer REQUIRED
應答碼

extra Object
響應數據（當應答碼10000時可能返回）

kpayMerchantNo String (15) REQUIRED
KPay商戶號

kpayTerminalNo String (8) REQUIRED
KPay終端號

batchNo String (6) REQUIRED
批次號

kpayMerchantNameZH String (1,36) REQUIRED
KPay商戶門店中文名

kpayMerchantNameEN String (1,100) REQUIRED
KPay商戶門店英文名

settlementTime Long REQUIRED
結算時間戳，精確到毫秒(UTC)。

data ObjectList

payMethod Long REQUIRED
支付方式（1：Visa，2：Mastercard，3：中國銀聯，4：微信，5：支付寶，6：American Express，7：Diners Club，8：JCB，9：銀聯雲閃付，11：八達通，12：Payme，14：FPS）

salesAmount String REQUIRED
收款金額

salesCount Integer REQUIRED
收款次數

voidAmount String REQUIRED
交易撤銷金額

voidCount Integer REQUIRED
交易撤銷筆數

refundAmount String REQUIRED
交易退款金額

refundCount Integer REQUIRED
交易退款筆數

authCompleteAmount String
預授權完成金額（僅限卡类交易，存在预授权相关结算数据或商户已开通預授權收款功能时返回）

authCompleteCount Integer
預授權完成筆數（僅限卡類交易，存在預授權相關結算數據或商户已開通預授權收款功能時返回）

authCompleteVoidAmount String
預授權完成撤銷金额（僅限卡類交易，存在預授權相關結算數據或商户已開通預授權收款功能時返回）

authCompleteVoidCount Integer
預授權完成撤銷筆數（僅限卡類交易，存在預授權相關結算數據或商户已開通預授權收款功能時返回）

請求示例

GET http://10.0.0.114:18080/v2/pos/query/settlement

Headers
{
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
響應信息
{
  "code": 10000,
  "extra":{
    "batchNo":"000006",
    "kpayMerchantNameEN":"SETTLEMENT",
    "kpayMerchantNameZH":"SETTLEMENT",
    "kpayMerchantNo":"852135000000001",
    "kpayTerminalNo":"00000702",
    "settlementTime":0
  },
  "data": [
    {
      "authCompleteAmount": "0.00",
      "authCompleteCount": 0,
      "authCompleteVoidAmount": "0.00",
      "authCompleteVoidCount": 0,
      "payMethod": 1,
      "refundAmount": "0.00",
      "refundCount": 0,
      "salesAmount": "20.00",
      "salesCount": 2,
      "voidAmount": "0.00",
      "voidCount": 0
    },
    {
      "payMethod": 14,
      "refundAmount": "5.20",
      "refundCount": 1,
      "salesAmount": "5.20",
      "salesCount": 1,
      "voidAmount": "0.00",
      "voidCount": 0
    }
  ]
}
Copy to clipboardErrorCopied





















打印自定義小票
POST/v2/pos/print

開發者通過此api發送打印指令，可實現打印自定義數據和樣式的小票。

使用場景：當第三方系統希望自行定義交易小票的式樣，可以通過這個接口去調用 KPOS 的打印機來打印自定義的小票。

注意：

若第三方系統決定採用自定義的小票，而非 KPOS 的標準小票時，必須確保自定義的小票符合 KPOS 的合規格式。詳情見“參考資料“中”小票格式要求“
第三方系統也可以選擇打印兩款小票，即 KPOS 的標準小票，額外再打印自定義小票，從而確保 KPOS 的標準小票可以符合合規要求。
請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7w

請求數據
printType enum REQUIRED
打印類型（TEXT：文字, LR_TEXT：同行左右文字, QR_CODE：二維碼, BAR_CODE：條形碼, IMAGE：圖片, FEED：換行）

textContent String (1,200)
打印文字內容（printType為TEXT時則必填）

leftTextContent String (1,100)
打印在同行左側的文字內容（printType為LR_TEXT時則必填）

rightTextContent String (1,100)
打印在同行右側的文字內容（printType為LR_TEXT時則必填）

textSize enum
打印文字的尺寸,取值範圍（S：小, M：中, L：大），默認為 M

qrcodeContent String (1,100)
打印二維碼內容,居中顯示（printType為QR_CODE時則必填）

qrcodeSize Integer
二維碼尺寸,取值範圍（100~380），默認取值：280

barcodeContent String (1,20)
打印條形碼內容，僅允許純數字，居中顯示（printType為BAR_CODE時則必填）

barcodeHeight Integer
條形碼高度，取值範圍（80~200），默認取值：100

image String
打印Base64圖片內容（printType為IMAGE時則必填）

alignment enum
對齊方式,僅printType為TEXT時有效，取值範圍（LEFT：居左,RIGHT：居右,CENTER：居中）,默認居左

feedLine Integer
出紙行數，取值範圍（1~50）

響應數據
code Integer REQUIRED
應答碼

請求示例

POST http://10.0.0.114:18080/v2/pos/print

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "steps": [
        {
            "printType": "IMAGE",
            "image": "圖片的Base64字符串"
        },
        {
            "printType": "TEXT",
            "alignment": "CENTER",
            "textContent": "KPay",
            "textSize": "L"
        },
        {
            "printType": "LR_TEXT",
            "leftTextContent": "顧客存根",
            "rightTextContent": "請妥善保存",
            "textSize": "M"
        },
        {
            "printType": "QR_CODE",
            "qrcodeContent": "abcdefg",
            "qrcodeSize": 280
        },
        {
            "printType": "BAR_CODE",
            "barcodeContent": "12345678",
            "barcodeHeight": 100
        },
        {
            "printType": "FEED",
            "feedLine": 5
        }
    ]
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000 ,
    "message":"Success" 
}
Copy to clipboardErrorCopied



















查詢終端狀態
GET/v2/pos/status/query

開發者使用該接口向KPOS查詢終端當前所處狀態。

使用場景：Kiosk模式下，POS系統會遇到請求響應50002 终端繁忙，但是又無法獲得終端狀態的場景。可以使用該接口來查詢終端當前所處狀態，再決定發送對應的Action請求。

注：終端狀態可參考終端狀態示例。

請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

響應數據
code Integer REQUIRED
狀態碼

message String
狀態說明

請求示例

GET http://10.0.0.114:18080/v2/pos/status/query

Headers
{
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 91000,
    "message": "Normal"
}
Copy to clipboardErrorCopied




















終端操作指令（Kiosk模式）
POST/v2/pos/action

終端在Kiosk模式下時可通過此接口發送特定指令操作終端。

請求頭信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7w

請求數據
action enum REQUIRED
操作指令,需要在特定頁面（POS_SIGNIN：pos簽到，QUERY_RETRY：二維碼查詢頁面- 重試查詢，QUERY_IGNORE：二維碼查詢頁面- 忽略是次交易，READ_CARD：卡識別頁面 - 重試讀卡，SALE_REVERSAL：首面 - 重試沖正，POS_GET_QR_CODE：正掃 - 獲取收款二維碼數據，POS_QR_QUERY：正掃 - 查詢交易結果）

響應數據
code Integer REQUIRED
應答碼

data Object
響應數據

message String
錯誤信息

請求示例

POST http://10.0.0.114:18080/v2/pos/action

Headers
{
    "Content-Type":"application/json",
    "timestamp":"1654652134298",
    "appId":"202xxxxxxxxxx",
    "nonceStr":"BlW41Z20zy801bcjBbBx7fQVYkHNoAm7",
    "signature":"hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
}
Copy to clipboardErrorCopied
Body
{
    "action": "POS_SIGNIN"
}
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000 ,
    "message":"Success",
    "data":{} 
}
Copy to clipboardErrorCopied













