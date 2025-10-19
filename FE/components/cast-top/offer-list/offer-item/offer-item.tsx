import React, {useEffect, useRef} from 'react'
import styles from './offer-item.module.css'
import {countTime} from '../../../../utils/formats'
import { prefectureValue } from '../../../../utils/constants'
import { getOfferTypeLabelByOfferType } from 'utils/jobConstant'

type OfferItemProps = {
  offerData: any
  isNewJob?: boolean
  offerTypeList: any[]
}

const getWorkPrefectures = (e: string) => {
  var prefectureList = e.split(',');
  var prefectures = "";
  var count = 0;
  for (var i = 0; i < prefectureList.length; i++) {
    if (Number(prefectureList[i]) == 1) {
      if (count == 0) {
        prefectures = prefectures + prefectureValue[i + 1];
      } else {
        return prefectures + ' 他';
      }
      count += 1;
    }
  }
  return prefectures;
}

const formatDate = (e: any) => {
  if (!e) {
    return '';
  }
  const options: Intl.DateTimeFormatOptions = {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'short',
  };
  let date = new Date(e)
  let formatted =  '回答締切：' + new Intl.DateTimeFormat('ja-JP', options).format(date) + 'まで';
  return formatted.replace(/\(([^)]+)\)/, '（$1）');
}

const OfferItem: React.FC<OfferItemProps> = ({ offerData, isNewJob, offerTypeList }) => {
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (containerRef.current) {
      containerRef.current.style.setProperty(
          '--background-image',
          `url(/uploaded/job/${!isNewJob ? offerData?.jobToken : offerData?.jobId}/${offerData?.mainImg}?d=690)`
      );
    }
  }, [isNewJob, offerData]);
  return (
    <a
      href={
        offerData?.jobId || offerData?.jobToken
          ? `/cast/job/${!isNewJob ? offerData?.jobToken : offerData?.jobId}`
          : `/cast/offer/${offerData?.offerToken}`
      }

      className={styles.link}
    >
      <div className={styles.wrapper}>
     

        <div
          ref={containerRef}
          className={`${styles.blurContainer}`}
        >
          <div className={styles.badge}>指名</div>
          <div className={styles.imageDiv}>
            <img src={`/uploaded/job/${!isNewJob ? offerData?.jobToken : offerData?.jobId}/${offerData?.mainImg}?d=690`} alt="Job Image" className={styles.clearImage} />
          </div>
        </div>
        <div className={styles.offerContent}>
          {offerData?.jobCatchCopy && (<div className={styles.jobCatchCopy}><span className={styles.jobCatchCopyTitle}>{offerData?.jobCatchCopy}</span></div>)}
          <div className={styles.offerInfoItem} style={{ marginTop: '5px' }}>
              <span
                  className={styles.jobOfferType}
                  style={{
                    marginRight: '5px'
                  }}
              >
                {getOfferTypeLabelByOfferType(offerData?.offerType, offerTypeList)}
              </span>
            <span
                className={styles.offerTypePrefecture}
                style={{
                  background: `url('/images/model/blue_dot.png') no-repeat left center/10px auto`,
                }}
            >
                {getWorkPrefectures(offerData?.workPrefectureId)}
              </span>
          </div>
          <div className={styles.offerTitle}>{offerData?.jobName}</div>
          <div className={styles.offerDateTime}>{formatDate(offerData?.recruitmentEndDatetime)}</div>
          <div className={styles.offerInfoList}>
            <div className={styles.offerMoreDetail} style={{ marginTop: '0.5rem' }}>
              {(offerData?.appearanceFee > 0) ? (<span
                className={`${styles.offerMoney}`}
                style={{
                  marginRight: '0.75rem',
                }}
              > {offerData?.appearanceFee.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",") + '円'}
                    <span className={styles.offerTax}>
                      {offerData?.hasTaxCode ? '（税込）' : ''}
                    </span>
              </span>) : <span> </span>}
              {countTime(offerData?.recruitmentEndDatetime) != null && (<span className={styles.offerDate}>{countTime(offerData?.recruitmentEndDatetime)}</span>)}
            </div>
          </div>
        </div>
      </div>
    </a>
  )
}

export default OfferItem
