/* eslint-disable @next/next/no-img-element */
import { useRouter } from 'next/router'
import { endCodeString, formatFloorNumber } from '../../../../utils/formats'
import styles from './BillPrint.module.css'
import moment from 'moment'
import CancleSectionCast from './CancleSectionCast'
import { useMemo } from 'react'

type IBillTemplate = {
  isDetail?: boolean
  billValue: {
    increaseType?: number
    orderId: string
    jobToken: string
    jobName: string
    applicantCount: number
    paymentType: number
    creditCompanyName: string
    totalRemunerationForCast: number
    totalSystemUsageFee: number
    paymentAmountNotIncludeTax: number
    paymentAmountIncludeTax: number
    invoiceAmount: number
    transactionDatetime: string
    workStartDatetime: string
    workEndDatetime: string
    subscribers: {
      profileCode: string
      nickname: string
    }[]
    clientId: number
    systemUsageFeeDiscounted: number
    jobType: number
    count: number
    addSettlementFlag: boolean
    overMatchingCommissionCost: number
    countCancelByCast?: number
    countCancelByClient?: number
    lastDateCanCel?: number
    matchingCommissionFreeCount: number
    settlementOrderCancels: Array<{
      id: number
      invoiceAmount: number
      remuneration: number
      consumptionTaxCost: number
      sonyPaymentCost: number
      matchingCommissionCost: number
      count: number
      registerDatetime: number
      creditCompanyName: null
      accountType: number
      paymentType: number
      transactionDatetime: number
      remarks: number
      matchingCommissionFreeCount: number
      addFeeTotal: number
      overMatchingCommissionCost: number
      addFee: number
      addSettlementFlag: boolean
      cancelRate: number
      cancelDate: number
      cancelReason: string
      isCancel: number
      jobToken: null
      companyName: null
      jobName: string
      issueNumber: null
    }>
    jobCancels: Array<{
      id: number
      jobId: number
      modelId: number
      orderId: number
      updateOrderId: number
      type: number
      rate: number
      amount: number
      reason: string
      remarks: string
      status: number
      profileCode: string
    }>
    cancelByCastDetails: Array<{
      name: string
      profileCode: string
    }>
    cancelByClientDetails: Array<{
      name: string
      profileCode: string
    }>
    clientName: string
    subdomain: string
  }
}
const BillTemplate = ({ isDetail = true, billValue }: IBillTemplate) => {
  const {
    increaseType,
    orderId,
    jobToken,
    jobName,
    applicantCount,
    paymentType,
    creditCompanyName,
    totalRemunerationForCast,
    totalSystemUsageFee,
    paymentAmountNotIncludeTax,
    paymentAmountIncludeTax,
    invoiceAmount,
    transactionDatetime,
    workStartDatetime,
    workEndDatetime,
    subscribers,
    clientId,
    systemUsageFeeDiscounted,
    jobType,
    count,
    addSettlementFlag,
    overMatchingCommissionCost,
    countCancelByClient = 0,
    countCancelByCast = 0,
    lastDateCanCel,
    settlementOrderCancels = [],
    jobCancels = [],
    matchingCommissionFreeCount,
    cancelByCastDetails,
    cancelByClientDetails,
    clientName,
    subdomain,
  } = billValue
  console.log('settlement = ', billValue)
  const router = useRouter()
  const { id } = router.query
  const objectPaymentType = {
    0: 'その他',
    1: 'クレジットカード',
    2: '銀行振込（請求書発行）',
  }
  const clientIdFormatted = 'CC' + (1000000 + clientId)?.toString().substring(1);
  let windowOrigin = (typeof window !== 'undefined') ? window.location.origin : 'https://cloudcasting.jp';
  if (subdomain && !windowOrigin.includes(subdomain)) {
    windowOrigin = windowOrigin.replace('//', '//' + subdomain + '.')
  }
  const offerDetailURL = windowOrigin + '/client/job/' + jobToken;
  const offerDetailMessageURL = windowOrigin + '/client/job/' + jobToken + '?tab=0';
  const handleRedirectOfferDetail = (e: any) => {
    e.preventDefault();
    window.open(offerDetailURL, '_blank');
  };
  const handleRedirectOfferMessage = (e: any) => {
    e.preventDefault();
    window.open(offerDetailMessageURL, '_blank');
  };
  const handleDirectPrint = (isReceipt: boolean) => {
    if (!isDetail) return
    const keycode = endCodeString(`${orderId}-${clientId}`)
    if (paymentType === 1 && creditCompanyName && isReceipt) {
      window.open(`/admin/receipt/${keycode}`, '_blank')
    } else {
      window.open(`/admin/bill/${id}`, '_blank')
    }
  }

  const currentSubscribers = useMemo(() => {
    if (jobCancels?.length) {
      const cancleProfileCode = jobCancels.map(({ profileCode }) => profileCode)
      return subscribers.filter(({ profileCode }) => !cancleProfileCode.includes(profileCode))
    }
    return subscribers
  }, [jobCancels, subscribers])

  const cancelsGroupbyRate = useMemo(() => {
    return settlementOrderCancels?.reduce((s: Array<any>, item) => {
      const hasItem = s.find(({ rate }) => rate === item.cancelRate)
      let amountItem = item.remuneration
      // if (!addSettlementFlag) {
      //   amountItem = Math.round((item.remuneration * item.cancelRate) / 100)
      // } else {
      //   const discountCost = item?.matchingCommissionFreeCount ? item?.overMatchingCommissionCost || 0 : 0
      //   amountItem = Math.round(((item.remuneration + discountCost) * item.cancelRate) / 100)
      // }
      if (hasItem) {
        const newHasItem = {
          amount: hasItem.amount + amountItem,
          people: hasItem.people + 1,
          rate: hasItem.rate,
        }
        return s.map((item) => {
          if (item.rate === newHasItem.rate) {
            return newHasItem
          }
          return item
        })
      }
      return [
        ...s,
        {
          amount: amountItem,
          people: 1,
          rate: item.cancelRate,
        },
      ]
    }, [])
  }, [settlementOrderCancels])

  return (
    <div className={styles.bill}>
      {!isDetail && (
        <div className={styles.bill__header}>
          <div className={styles.header__title}>
            <img
              src="/images/client/after201909/beforelogin/logo.png"
              alt="クラウドキャスティング"
              className={styles.header__logo}
            />
            <span>クラウドキャスティング利用明細</span>
          </div>
          <button className={styles.no__print} onClick={() => window.print()}>
            印刷する
          </button>
        </div>
      )}
      <div className={`${styles.bill__detail__header} ${isDetail && styles.p82}`}>
        {!isDetail && (
          <>
          <div style={{display:'inline-grid'}}>
          <span style={{marginBottom:'10px'}}>{clientName}（{clientIdFormatted}）</span>
          <span>{`オファーID： ${jobToken}`}</span>
          </div>
          
          </>
        )}
        {isDetail && (
          <span>{`オファーID：「${jobToken}」 の詳細は、以下となります。`}</span>
        )}
       
        {isDetail && (
          <div style={{ display: 'flex', gap: '10px', justifyContent: 'center', flexWrap: 'wrap' }}>
            {creditCompanyName ? (
              <a
                href="javascript:void(0);"
                className={styles.bill__detail__head__link}
                onClick={() => handleDirectPrint(true)}
              >
                {countCancelByCast || countCancelByClient ? '領収書兼返金明細書を表示' : '領収書を表示'}
                <div className={styles.bill__detail__head__link__icon}></div>
              </a>
            ) : (
              <></>
            )}
            <a
              href="javascript:void(0);"
              className={styles.bill__detail__head__link}
              onClick={() => handleDirectPrint(false)}
            >
              印刷用ページを表示
              <div className={styles.bill__detail__head__link__icon}></div>
            </a>
          </div>
        )}
      </div>
      <div className={[styles.bill__detail__stack, styles.mb24].join(' ')}>
        <div className={styles.bill__detail__title}>決済日（個別契約成立日）</div>
        <div className={styles.bill__detail__value}>
          {isDetail
            ? moment(new Date(transactionDatetime)).format('yyyy/MM/DD HH:mm')
            : moment(new Date(transactionDatetime)).format('yyyy/MM/DD')}
        </div>
      </div>
      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>オファー名</div>
        <div className={styles.bill__detail__value}>{jobName}</div>
      </div>
      {jobType === 0 ? (
        <div className={styles.bill__detail__stack}>
          <div className={styles.bill__detail__title}>募集人数</div>
          <div className={styles.bill__detail__value}>{applicantCount}人</div>
        </div>
      ) : (
        <></>
      )}
      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>起用人数</div>
        <div className={styles.bill__detail__value}>
          {count - countCancelByCast - countCancelByClient}人
          <div style={{ marginTop: '10px' }}>
            {currentSubscribers.map((subscriber) => (
              <div key={subscriber.profileCode}>{subscriber.nickname}（{subscriber.profileCode}）</div>
            ))}
          </div>
        </div>
      </div>
      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>出演開始予定日</div>
        <div className={styles.bill__detail__value}>
          {isDetail
            ? moment(new Date(workStartDatetime)).format('yyyy/MM/DD HH:mm')
            : moment(new Date(workStartDatetime)).format('yyyy/MM/DD')}
        </div>
      </div>
      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>出演終了予定日</div>
        <div className={styles.bill__detail__value}>
          {isDetail
            ? moment(new Date(workEndDatetime)).format('yyyy/MM/DD HH:mm')
            : moment(new Date(workEndDatetime)).format('yyyy/MM/DD')}
        </div>
      </div>
      <div className={[styles.bill__detail__stack, styles.mb24].join(' ')}>
        <div className={styles.bill__detail__title}>出演日（撮影・投稿・納品などの完了日）</div>
        <div className={styles.bill__detail__value}>
          {isDetail
            ? moment(new Date(workEndDatetime)).format('yyyy/MM/DD HH:mm')
            : moment(new Date(workEndDatetime)).format('yyyy/MM/DD')}
        </div>
      </div>

      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>クラウドキャスティング利用規約</div>
        <div className={styles.bill__detail__value}>
          <a href={'https://guide.cloudcasting.jp/terms/'} target={'_blank'} className={styles.bill__href}>https://guide.cloudcasting.jp/terms/</a>
        </div>
      </div>
      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>オファー内容</div>
        <div className={styles.bill__detail__value}>
          <a href='#' onClick={handleRedirectOfferDetail} className={styles.bill__href}>{offerDetailURL}</a>
        </div>
      </div>
      <div className={[styles.bill__detail__stack, styles.mb24].join(' ')}>
        <div className={styles.bill__detail__title}>メッセージ</div>
        <div className={styles.bill__detail__value}>
          <a href='#' onClick={handleRedirectOfferMessage} className={styles.bill__href}>{offerDetailMessageURL}</a>
        </div>
      </div>

      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>支払い方法</div>
        <div className={styles.bill__detail__value}>
          {objectPaymentType[paymentType as keyof typeof objectPaymentType]}
        </div>
      </div>
      <div className={[styles.bill__detail__stack, styles.mb24].join(' ')}>
        <div className={styles.bill__detail__title}>
          {creditCompanyName && paymentType !== 0 ? 'カード種別' : 'お支払い期限'}
        </div>
        <div className={styles.bill__detail__value}>
          {creditCompanyName || '決済日の翌月末日（金融機関休業日の場合は前営業日）'}
        </div>
      </div>
      <div className={styles.bill__detail__stack}>
        <div className={styles.bill__detail__title}>
          {increaseType && increaseType == 2 ? 'キャスト報酬総額（税込）' : 'キャスト報酬総額（税抜）'}
        </div>
        <div className={styles.bill__detail__value}>{formatFloorNumber(totalRemunerationForCast)}円</div>
      </div>
      {!addSettlementFlag ? (
        <div className={styles.bill__detail__stack}>
          <div className={styles.bill__detail__title}>
            {increaseType && increaseType == 2 ? 'システム利用料総額（税込）' : 'システム利用料総額（税抜）'}
          </div>
          <div className={styles.bill__detail__value}>{formatFloorNumber(totalSystemUsageFee)}円</div>
        </div>
      ) : (
        <div className={styles.bill__detail__stack}>
          <div className={styles.bill__detail__title}>
            {increaseType && increaseType == 2 ? 'システム利用料総額（税込）' : 'システム利用料総額（税抜）'}
          </div>
          <div className={styles.bill__detail__value}>{formatFloorNumber(overMatchingCommissionCost)}円</div>
        </div>
      )}
      {!!cancelsGroupbyRate.length && (
        <div className={styles.bill__detail__stack}>
          <div className={styles.bill__detail__title}>{increaseType && increaseType == 2 ? 'キャンセル手数料（税込）' : 'キャンセル手数料（税抜）'}</div>
          <div className={[styles.bill__detail__value, styles.bill__detail__value__column].join(' ')}>
            {cancelsGroupbyRate.map((jobCancel) => (
              <p key={jobCancel.rate}>
                <span>{formatFloorNumber(jobCancel.amount)}円</span>
                <span>
                  {` （クライアント都合：ご利用代金の ${new Intl.NumberFormat('ja-JP').format(
                    Math.floor(jobCancel.rate)
                  )}％） `}
                </span>
                {jobCancel.people > 1 && <span>{jobCancel.people}人</span>}
              </p>
            ))}
          </div>
        </div>
      )}
      {matchingCommissionFreeCount && !addSettlementFlag ? (
        <div className={styles.bill__detail__stack}>
          <div className={styles.bill__detail__title}>システム利用料（ディスカウント）</div>
          <div className={styles.bill__detail__value}>△{formatFloorNumber(systemUsageFeeDiscounted)}円</div>
        </div>
      ) : (
        <></>
      )}
      {increaseType && increaseType == 2 ? (
        <></>
      ) : (
        <>
          <div className={styles.bill__detail__stack}>
            <div className={styles.bill__detail__title}>ご利用金額（税抜）</div>
            <div className={styles.bill__detail__value}>{formatFloorNumber(paymentAmountNotIncludeTax)}円</div>
          </div>
          <div className={[styles.bill__detail__stack, styles.mb24].join(' ')}>
            <div className={styles.bill__detail__title}>消費税額（税率10％）</div>
            <div className={styles.bill__detail__value}>{formatFloorNumber(paymentAmountIncludeTax)}円</div>
          </div>
        </>
      )}

      <CancleSectionCast
        countCancelByClient={countCancelByClient}
        countCancelByCast={countCancelByCast}
        lastDateCanCel={lastDateCanCel}
        isDetail={isDetail}
        cancelByCastDetails={cancelByCastDetails}
        cancelByClientDetails={cancelByClientDetails}
      />
      <div className={[styles.bill__detail__footer, styles.mb81].join(' ')}>
        <div className={styles.bill__footer__title}>ご利用金額（税込）</div>
        {increaseType && increaseType == 2 ? (
          <div className={styles.bill__footer__value}>{formatFloorNumber(paymentAmountNotIncludeTax)}円</div>
        ) : (
          <div className={styles.bill__footer__value}>{formatFloorNumber(invoiceAmount)}円</div>
        )}
      </div>
    </div>
  )
}
export default BillTemplate
