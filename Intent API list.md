Intent API列表

拉起KPos

當KPos應用未啟動或處於後台運行時，可通過以下方式拉起KPOS。

代碼示例
try {
  val intent = Intent()
  val clsName = "com.kpos.app.view.login.StartActivity"
  val pkName = "com.kpos.app"
  intent.setComponent(ComponentName(pkName, clsName))
  intent.putExtra("appId", "202xxxxxxxxxx")
  intent.putExtra("packageName", `your package name`)
  startActivity(intent)
} catch (e: Exception) {
  
}
Copy to clipboardErrorCopied




數據接收

開發者需要提前在自身項目中新建一個Activity,類名為KPayEntryActivity,並存放在應用包名.kp文件夾中。AndroidManifest中為該Activity添加android:exported="true"屬性。
當KPOS完成對應的Action流程後會主動拉起該Activity並回調結果。


KPayEntryActivity示例

class KPayEntryActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
      super.onCreate(savedInstanceState)
      handleIntent(intent)
  }

  override fun onNewIntent(intent: Intent?) {
      super.onNewIntent(intent)
      handleIntent(intent)
  }

  private fun handleIntent(intent: Intent?){
      val code = intent?.getIntExtra("code", 0)
      val action = intent?.getStringExtra("actionCode")
      val msg = intent?.getStringExtra("msg")
      val dataStr = intent?.getStringExtra("data")
      //處理接收到的數據

      finish()
  }

  override fun finish() {
      super.finish()
      //移除動畫
      overridePendingTransition(0,0)
  }
}
Copy to clipboardErrorCopied
<activity android:name=".kp.KPayEntryActivity"
          android:exported="true"
          android:launchMode="singleTop"
          android:taskAffinity="your.package.name"
          />
Copy to clipboardErrorCopied
通用規則

請求方式：使用Intent中的action作為目標API標記
請求數據：除了共用的請求參數使用單獨的Intent Extra傳遞外，各Api的請求數據統一使用intent.pueExtra("data","xxxx")存放
請求間隔：同一接口請求間隔必須大於 800 毫秒，否則會返回 50004 “請求過於頻繁” 的錯誤。
時間戳要求：請求參數中 timestamp 需為當前時間（UTC 精確至毫秒），且與 POS 機當前時間相差不多於2分鐘，否則會返回 10001 “參數無效” 的錯誤。
數字簽名

由於使用Intent的方式發起請求，與網絡請求方式不同，沒有POST或GET請求，且沒有URL等數據，因此數字簽名規則如下:

請求簽名串⼀共有四⾏，每⾏為⼀個參數

⾏尾以\n（換⾏符，ASCII 編碼值為0x0A）結束，包括最後⼀⾏

如果參數本身以\n 結束，也需要附加⼀個\n

示例：以ACTION: com.kpos.app.action.SALE為例。

第一步：獲取發起請求時的時間戳（timestamp），即格林威治時間1970年01⽉01⽇00時00分00秒起⾄現在的總毫秒數，作為時間戳參數。KPOS會拒絕處理很久之前發起的請求，請開發者保持⾃身系統時間的準確性。時間戳為：1654652134298。

第二步：⽣成⼀個32 位的隨機字符串（nonceStr），KzUETJOSySu3oSR97sp6mxEM5XS2dN5I

第三步：根據接口要求組裝對應的請求類並轉換成JSON數據：{"outTradeNo":"20xxxxxxxxxxxx1","payAmount":"000000000100","tipsAmount":"000000000000","payCurrency":"344"}。

構造的請求簽名串為：

com.kpos.app.action.SALE\n
1654652134298\n
KzUETJOSySu3oSR97sp6mxEM5XS2dN5I\n
{"outTradeNo":"20xxxxxxxxxxxx1","payAmount":"000000000100","tipsAmount":"000000000000","payCurrency":"344"}\n
Copy to clipboardErrorCopied
第四步：使⽤應用簽到返回的appPrivateKey對待簽名串進⾏SHA256 with RSA 簽名，並對簽名結果進⾏Base64編碼得到簽名值：

m25sukBsk2DWBAgkyjAhUZVlJdHOdeI/99RsYCSXYd4qM3UpFP4G5BjfWf5/jp4o260BptwWSLA9UXj/oifwNkoCLkWoxkVMx8DoZvlz7GdbdPozzpt/wCQMrzzbjWCvF8ElOScA+/mD5cAi8g9wDsOcuKNUNNJPqVPpbEBzWIzEoSbv+eoRja7g1P1LRm2SusLzGwYDRvX4KFotS1o7QQxoTRxxeXS2pLcb8fTWvu+iryfvDVV/Rhl3BsF63IVAwskWOO9/D5cKFC5eGHHcZZTrq3FrAyCji5+rH/ldg8/L6y04fkKm931ecFpXRl8Ux178eBeCPE9vzhFY2rDZog==
Copy to clipboardErrorCopied
















應用簽到
ACTIONcom.kpos.app.action.SIGN_IN

開發者使用該接口向KPOS進行簽到，獲取KPOS的工作密鑰。工作密鑰會在KPOS結算簽退後失效,失效後需要重新獲取。

Intent Extra信息
timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

callPackage String REQUIRED
發起方應用包名，例：your.package.name

請求數據
appId String (1,32) REQUIRED
開發者應用ID

appSecret String (1,64) REQUIRED
開發者應用密鑰

響應數據
code Integer REQUIRED
應答碼

action String REQUIRED
當前結果的Action類型

data Object
響應數據（當應答碼10000時可能返回）

platformPublicKey String (1,2048) REQUIRED
平台工作公鑰

appPrivateKey String (1,2048) REQUIRED
應用工作私鑰

message String
錯誤信息（當應答碼非10000時返回）

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val jsonData = Gson().toJson(SignInBody().apply {
    appId = "202xxxxxxxxxx"
    appSecret = "hXKbWYyHH/H05Rjd6TC0x7LzJg4v2aw7Kg/Kjv5oMz0jjh2qG4SHWwTymQ4jmCCjmzqyC3gEM3ARXBicbdlp1TWrPJgg51w9uc4SIRwnQhHh0FackKXFBjsMFDnJEl+VzLPueyFAy50jeaS1lUIZu7r2cD/TDUKiyucDKaZ4fwNmgsHUDmchqka8dT5JnqlCLs0lEQEkxmLzxvnay+eLAmiM8hzbq4NoHgCoAriCbqPcseUUJmUBMdLt+/lJa+qL8f2yFJRFpO69u3KFd8bt7/SqPZEwZaKroB2trqm9PotaGvLMOjvVvHnyQ8acdY0owBaae7l6LDZIUQHvhaHzMQ=="
})
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.SIGN_IN"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "action": "com.kpos.app.action.SIGN_IN",
    "data": {
        "platformPublicKey": "eyJhbGciOiJSUzI1N******************************************************ZVnQ",
        "appPrivateKey": "eyJhbGciOiJSUzI1N******************************************************ZVnQ"
    }
}
Copy to clipboardErrorCopied














查詢交易
ACTIONcom.kpos.app.action.SALE_CHECK

開發者使用該接口向KPOS發起消費查詢請求，查詢交易信息。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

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

action String REQUIRED
當前結果的Action類型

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
支付方式（1：Visa，2：Mastercard，3：中國銀聯，4：微信，5：支付寶，6：American Express，7：Diners Club，8：JCB，9：銀聯雲閃付，11：八達通，12：Payme，14:FPS）

transactionType Long REQUIRED
交易類型（1：消費，2：退貨，3：冲正，4：預授權，5：預授權完成，6：消費撤銷，7：小費調整，8：小費撤銷，9：預授權撤銷，10：預授權完成撤銷）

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
KPOS 版本號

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

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(SaleCheckBody().apply {
    this.outTradeNo = "20xxxxxxxxxxxxx2"
})
val signature = getSignature("com.kpos.app.action.SALE_CHECK",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.SALE_CHECK"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied
響應信息
{
    "code": 10000,
    "action": "com.kpos.app.action.SALE_CHECK",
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


























消費交易
ACTIONcom.kpos.app.action.SALE

開發者使用該接口向KPOS發起消費請求，喚起KPOS收銀界面。喚起收銀界面後需要客人進行刷卡或掃碼支付，KPOS交易默認超時時間為65秒，如在65秒後沒有收到回調，可以調用查詢接口進行查詢。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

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
支付類型（1：卡類，2：二維碼正掃，3：二維碼反掃，4: 八達通，5: 八達通二維碼正掃，6：Payme正掃，7：Payme反掃，8：FPS正掃）

payCurrency String (1,4) REQUIRED
支付貨幣代碼，當前僅支持344（HKD）

callbackUrl String (1,256)
支付回調鏈接，有上送該字段則KPOS會在支付成功後回調該鏈接通知支付信息

qrCodeContent String (1,256)
支付渠道二維碼串碼 (Kiosk模式下發起反掃交易時必填)

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPOS不打印本次交易小票）

remark String (1,256)
商戶自定義信息（此字段會在其商戶日結、月結結算報表中出現）

discountAmount String (12)
優惠金額，格式000000000100，單位：最小貨幣單位（僅KPayPOS設備前台應用可使用）

discountDescription String (1,128)
優惠說明（僅KPayPOS設備前台應用可使用）

frontCamera Boolean
使用前置攝像頭（當支付類型為二維碼反掃,frontCamera為true則自動使用前置攝像頭）

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(SaleBody().apply {
    this.outTradeNo = "20xxxxxxxxxxxx1"
    this.payAmount = "000000000100"
    this.tipsAmount = "000000000000"
    this.payCurrency = "344"
})
val signature = getSignature("com.kpos.app.action.SALE",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.SIGN_IN"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", "202xxxxxxxxxx")
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied




















撤銷交易
ACTIONcom.kpos.app.action.SALE_CANCEL

開發者使用該接口向KPOS發起消費撤銷請求，喚起KPOS進入撤銷流程。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

originOutTradeNo String (1,32) REQUIRED
原交易商戶訂單號（即:消費交易時上送的outTradeNo）

callbackUrl String (1,256)
撤銷回調鏈接，有上送該字段則KPOS會在撤銷成功後回調該鏈接通知交易信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPOS不打印本次交易小票）

managerPassword String
管理員密碼，撤銷交易允許傳遞管理員密碼以此跳過終端中的管理員密碼校驗流程（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(SaleVoidBody().apply {
    this.outTradeNo = "20xxxxxxxxxxxxx2"
    this.originOutTradeNo = "20xxxxxxxxxxxxx1"
})
val signature = getSignature("com.kpos.app.action.SALE_CANCEL",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.SALE_CANCEL"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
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
ACTIONcom.kpos.app.action.SALE_REFUND

開發者使用該接口向KPOS發起交易退款請求，喚起KPOS進入退款流程。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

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
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPOS不打印本次交易小票）

managerPassword String REQUIRED
管理員密碼（傳遞的管理員密碼需要使用簽到返回的平台工作密鑰platformPublicKey進行RSA加密）

refundAmount String (12)
退款金額，格式000000000100，單位：最小貨幣單位

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(RefundBody().apply {
  this.outTradeNo = "20xxxxxxxxxxxxx2"
  this.refundType = 1
  this.refundAmount = "000000000100"
  this.refNo = "516103263184"
  this.commitTime = 1749557640956
  this.managerPassword = "NbWENhhGF7gn2/fhFitkYYvq9+9kEOueP7xebglfMRaW7iGHMEPk4fIdxBCinFwMFQBB+/dLLY3Z9T3fIrRyDQGOpY2VqwyBFfm4Op5rU4kfvLwzPxNvE6xQ1QRvSnS4VFerttXoVTdpsKi6fdhY+Xiu4eDKDjwcTJuQTaZeGrot7w9WecW8TgD9Geeet+3/mDfRRp1Bmwt/4xaUYYZieytJsLyGINvz6fLERxFwN3PGbihnIDGmYZYwb1CyFeYy7DSR4g8Ztg4jwhYuqr2eEOr4GTeHKBc3UEORKJAoVI1ql1y3bgaMNG8QSKU1wSRcXggXDwLuK6i154FkBJtcxA="
})
val signature = getSignature("com.kpos.app.action.SALE_REFUND",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app", 
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.SALE_REFUND"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied
管理員密碼加密
const publicKey = forge.pki.publicKeyFromPem(pubKey);
const encryptedText = forge.util.encode64(
    publicKey.encrypt(data, 'RSAES-PKCS1-V1_5', {
        md: forge.md.sha1.create(),
        mgf: forge.mgf.mgf1.create(forge.md.sha1.create())
}),);
Copy to clipboardErrorCopied




















小費調整
ACTIONcom.kpos.app.action.TIP_ADJUST

開發者使用該接口向KPOS發起小費調整請求，對原交易進行小費追加操作。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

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
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPOS不打印本次交易小票）

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(TipAdjustmentBody().apply {
    this.outTradeNo = "20xxxxxxxxxxxxx2"
    this.originOutTradeNo = "20xxxxxxxxxxxxx1"
    this.tipsAmount = "000000000100"
})
val signature = getSignature("com.kpos.app.action.TIP_ADJUST",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.TIP_ADJUST"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied



















小費調整撤銷
ACTIONcom.kpos.app.action.TIP_ADJUST_CANCEL

開發者使用該接口向KPOS發起小費調整撤銷請求，進入小費調整撤銷流程。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號（不可重復，每筆交易都需要確保唯一，避免使用特殊符號）

originOutTradeNo String (1,32) REQUIRED
原交易商戶訂單號（即:進行小費調整時上送的outTradeNo）

callbackUrl String (1,256)
小費調整撤銷回調鏈接，有上送該字段則KPOS會在撤銷成功後回調該鏈接通知交易信息

includeReceipt Boolean
是否返回KPay小票數據（includeReceipt為true時返回小票數據，且KPOS不打印本次交易小票）

managerPassword String
管理員密碼，小費調整撤銷交易允許傳遞管理員密碼以此跳過終端中的管理員密碼校驗流程（傳遞的管理員密碼需要使用簽到返回的platformPublicKey進行RSA加密）

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(TipAdjustmentVoidBody().apply {
    this.outTradeNo = "20xxxxxxxxxxxxx2"
    this.originOutTradeNo = "20xxxxxxxxxxxxx1"
})
val signature = getSignature("com.kpos.app.action.TIP_ADJUST_CANCEL",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.TIP_ADJUST_CANCEL"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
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
ACTIONcom.kpos.app.action.SALE_CLOSE

開發者使用該接口向KPOS發起消費關閉請求，喚起KPOS取消當前交易。僅限關閉Saas轉發的交易

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

請求數據
outTradeNo String (1,32) REQUIRED
商戶訂單號

響應數據
code Integer REQUIRED
應答碼

action String REQUIRED
當前結果的Action類型

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(SaleCloseBody().apply {
    this.outTradeNo = "20xxxxxxxxxxxxx2"
})
val signature = getSignature("com.kpos.app.action.SALE_CLOSE",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.SALE_CLOSE"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied
響應信息
{
  "code": 10000,
  "action": "com.kpos.app.action.SALE_CLOSE"
}
Copy to clipboardErrorCopied
























結算&簽退
ACTIONcom.kpos.app.action.SETTLEMENT

開發者使用該接口向KPOS發起結算並簽退的操作。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7

callPackage String REQUIRED
發起方應用包名，例：your.package.name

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

action String REQUIRED
當前結果的Action類型

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(SettlementBody().apply {
    this.settlementReceipt = true
    this.detailsReceipt = true
    this.autoSignIn = false
})
val signature = getSignature("com.kpos.app.action.SETTLEMENT",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.SETTLEMENT"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied
響應信息
{
  "code": 10000,
  "action": "com.kpos.app.action.SETTLEMENT"
}
Copy to clipboardErrorCopied






















打印自定義小票
ACTIONcom.kpos.app.action.PRINT

開發者通過此api發送打印指令，可實現打印自定義數據和樣式的小票。

Intent Extra信息
appId String REQUIRED
應用ID，例：202xxxxxxxxxx。

signature String REQUIRED
簽名字符串。

timestamp Long REQUIRED
當前時間戳，精確到毫秒(UTC)。

nonceStr String REQUIRED
32位隨機字符串，例：BlW41Z20zy801bcjBbBx7fQVYkHNoAm7w

callPackage String REQUIRED
發起方應用包名，例：your.package.name

請求數據
showDialog Boolean
是否顯示打印彈窗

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

action String REQUIRED
當前結果的Action類型

請求示例

val intent = Intent()
val timestamp = System.currentTimeMillis()
val nonceStr = "BlW41Z20zy801bcjBbBx7fQVYkHNoAm7"
val jsonData = Gson().toJson(PrintBody().apply {
    this.showDialog = true
    this.steps = listOf(
        Step().apply {
            printType = PrintBody.PrintType.TEXT.name
            textContent = "KPay recepit"
            setTextSize(PrintBody.PrintTextSize.L.name)
            setAlignment("CENTER")
        },
        Step().apply {
            printType = PrintBody.PrintType.TEXT.name
            textContent = "============================="
            setTextSize(PrintBody.PrintTextSize.M.name)
            setAlignment("CENTER")
        }
    )
})
val signature = getSignature("com.kpos.app.action.PRINT",timestamp,nonceStr,jsonData)
intent.apply {
    component = ComponentName("com.kpos.app",
        "com.kpos.app.server.IntentApiActivity")
    action = "com.kpos.app.action.PRINT"
    putExtra("callPackage","your.package.name")
    putExtra("timestamp",timestamp)
    intent.putExtra("appId", SharedPreferencesUtil.get().getAppId())
    intent.putExtra("nonceStr", nonceStr)
    intent.putExtra("signature", signature)
    putExtra("data",jsonData)
}
startActivity(intent)
Copy to clipboardErrorCopied
響應信息
{
  "code": 10000,
  "action": "com.kpos.app.action.PRINT"
}
Copy to clipboardErrorCopied








