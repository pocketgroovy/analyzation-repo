import moment from 'moment'
import styles from './BillPrint.module.css'

type TCancleSectionCastProps = {
  countCancelByClient?: number
  countCancelByCast?: number
  lastDateCanCel?: number
  isDetail?: boolean
  cancelByCastDetails: Array<{
    name: string
    profileCode: string
  }>
  cancelByClientDetails: Array<{
    name: string
    profileCode: string
  }>
}

const CancleSectionCast = ({
  countCancelByClient = 0,
  countCancelByCast = 0,
  lastDateCanCel,
  isDetail = true,
  cancelByCastDetails,
  cancelByClientDetails,
}: TCancleSectionCastProps) => {
  if (!lastDateCanCel && !countCancelByClient && !countCancelByCast) {
    return null
  }
  return (
    <div className={[styles.mb24].join(' ')}>
      {lastDateCanCel && (
        <div className={styles.bill__detail__stack}>
          <div className={styles.bill__detail__title}>キャンセル日（個別契約解約日）</div>
          <div className={styles.bill__detail__value}>
            {isDetail
              ? moment(new Date(lastDateCanCel)).format('yyyy/MM/DD HH:mm')
              : moment(new Date(lastDateCanCel)).format('yyyy/MM/DD')}
          </div>
        </div>
      )}
      {(!!countCancelByClient || !!countCancelByCast) && (
        <div className={styles.bill__detail__stack}>
          <div className={styles.bill__detail__title}>キャンセルされた内容</div>
          <div className={[styles.bill__detail__value, styles.bill__detail__value__column].join(' ')}>
            {countCancelByClient > 0 && <div>
              <p>クライアント都合：{countCancelByClient}人</p>
              <div style={{ marginTop: '10px' }}>
                {cancelByClientDetails.map((castCancel) => (
                    <div key={castCancel.profileCode}>{castCancel.name}（{castCancel.profileCode}）</div>
                ))}
              </div>
            </div>}
            {countCancelByCast > 0 && <div>
              <p>キャスト都合：{countCancelByCast}人</p>
              <div style={{ marginTop: '10px' }}>
                {cancelByCastDetails.map((castCancel) => (
                    <div key={castCancel.profileCode}>{castCancel.name}（{castCancel.profileCode}）</div>
                ))}
              </div>
            </div>}
          </div>
        </div>
      )}
    </div>
  )
}

export default CancleSectionCast
