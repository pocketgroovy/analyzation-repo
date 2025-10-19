import { Box, Stack, Typography } from '@mui/material'
import { BasicInformation, OfferInformation, PaymentInformation, PaymentTerms } from '../organisms'
import { IPaymentDetail } from '../types'
import styles
    from "~/invoice/templates/PaymentDetail/PaymentDetail.module.css";

const EnterprisePaymentDetail = ({ paymentDetail }: { paymentDetail: IPaymentDetail }) => {
  return (
    <Stack width={'100%'} flexDirection={'column'} rowGap={3}>
      <Box width={'100%'} textAlign={'center'}>
          <Typography >
              <div className={styles.head__container}>
                  <p>出演明細書</p>
                  <div className={styles.print__container}>
                      <button className={styles.print__btn}  onClick={() => window.print()}>
                          印刷する
                      </button>
                  </div>
              </div>
          </Typography>
      </Box>
      <OfferInformation
        jobName={paymentDetail.jobName}
        jobToken={paymentDetail.jobToken}
        clientName={paymentDetail.clientName}
        clientUrl={paymentDetail.clientUrl}
        transactionDatetime={paymentDetail.transactionDatetime}
        operationEndDatetime={paymentDetail.operationEndDatetime}
        isEnterprise
      />
      <BasicInformation
        paymentDueDate={paymentDetail.paymentDueDate}
        accountHolderName={paymentDetail.accountHolderName}
        accountHolderNameKana={paymentDetail.accountHolderNameKana}
        hasTaxCode={paymentDetail.hasTaxCode}
        isEnterprise
      />
      <PaymentInformation
        increaseType={paymentDetail.increaseType}
        remuneration={paymentDetail.remuneration}
        serviceFee={paymentDetail.serviceFee}
        balance={paymentDetail.balance}
        hasTaxCode={paymentDetail.hasTaxCode}
      />
      <div className={styles.print__space}></div>
      {paymentDetail.increaseRemunerations?.map((remunerations, idx) => (
        <PaymentInformation
          increaseType={paymentDetail.increaseType}
          key={remunerations.remunerationId}
          index={idx + 1}
          remuneration={remunerations.remuneration}
          serviceFee={remunerations.serviceFee}
          balance={remunerations.balance}
          hasTaxCode={paymentDetail.hasTaxCode}
        />
      ))}
      <PaymentTerms
        modelName={paymentDetail.modelName}
        profileCode={paymentDetail.profileCode}
        jobToken={paymentDetail.jobToken}
        subscriberId={paymentDetail.subscriberId}
        offerId={paymentDetail.offerId}
        isEnterprise
        jobType={paymentDetail.jobType}
      />
    </Stack>
  )
}

export default EnterprisePaymentDetail
