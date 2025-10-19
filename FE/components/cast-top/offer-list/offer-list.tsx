import React from 'react'
import OfferItem from './offer-item/offer-item'

import styles from './offer-list.module.css'

type OfferListProps = {
  title: string
  listOfferData: any[]
  isNewJob?: boolean
  offerTypeList: any[]
}
const OfferList: React.FC<OfferListProps> = ({ title, listOfferData, isNewJob, offerTypeList }) => {
  return (
    <div className={styles.wrapper}>
      <h2 className={styles.title}>{title}</h2>
      {listOfferData?.map((offer: any, index: number) => (
        <OfferItem key={index} offerData={offer} isNewJob={isNewJob} offerTypeList={offerTypeList} />
      ))}
    </div>
  )
}

export default OfferList
