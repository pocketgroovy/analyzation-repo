import { Box, Button, Icon, Stack, Typography } from '@mui/material'
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos'
import { BasicInformation, OfferInformation, PaymentInformation, PaymentTerms } from '../../organisms'
import { IPaymentDetail } from '../../types'
import styles
    from "~/invoice/templates/PaymentDetail/PaymentDetail.module.css";

const PaymentDetail = ({ paymentDetail, isAdmin = false }: { paymentDetail: IPaymentDetail; isAdmin?: boolean }) => {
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
      />
      <BasicInformation
        paymentDueDate={paymentDetail.paymentDueDate}
        accountHolderName={paymentDetail.accountHolderName}
        accountHolderNameKana={paymentDetail.accountHolderNameKana}
        hasTaxCode={paymentDetail.hasTaxCode}
      />
      <PaymentInformation
        remuneration={paymentDetail.remuneration}
        serviceFee={paymentDetail.serviceFee}
        balance={paymentDetail.balance}
        hasTaxCode={paymentDetail.hasTaxCode}
        increaseType={0}
      />
      {paymentDetail.increaseRemunerations?.map((remunerations, idx) => (
        <PaymentInformation
          key={remunerations.remunerationId}
          index={idx + 1}
          remuneration={remunerations.remuneration}
          serviceFee={remunerations.serviceFee}
          balance={remunerations.balance}
          hasTaxCode={paymentDetail.hasTaxCode}
          increaseType={paymentDetail.increaseType}
        />
      ))}
      <div className={styles.print__space__2}></div>
      <PaymentTerms
        modelName={paymentDetail.modelName}
        profileCode={paymentDetail.profileCode}
        jobToken={paymentDetail.jobToken}
        subscriberId={paymentDetail.subscriberId}
        offerId={paymentDetail.offerId}
        jobType={paymentDetail.jobType}
        isAdmin={isAdmin}
        inProduction={paymentDetail.inProduction}
      />
      {!isAdmin && (
        <Stack alignItems={'end'} justifyContent={'center'} style={{ cursor: 'pointer' }}>
          <Box display={'flex'} alignItems={'center'} justifyContent={'center'}>
            <Typography color={'#fdb650'} fontWeight={300}>
              あなたのお仕事履歴
            </Typography>
            <ArrowForwardIosIcon sx={{ color: '#fdb650', fontSize: 16, marginLeft: 0.5 }} />
          </Box>
        </Stack>
      )}
    </Stack>
  )
}

export default PaymentDetail
