import Link from 'next/link';
import { edit } from 'utils/jobConstant';
import { dataClientInfo, getDataFieldJob } from '~/constants/dataFieldJob';
import TableJob from '../TableJob';
import TableJob1 from '../TableJob1';
import style from './style.module.css';
const OfferDetail = ({ data, client, datajob, dataShow, offerTypeList }: any) => {
  return (
    <>
      <div>
        <TableJob1 job={data} refinedSubscribers={datajob.castList} style={style} />
        {dataClientInfo.map((table, index: number) => {
          return <TableJob job={data} data={client} key={index} table={table} style={style} offerTypeList={offerTypeList} />;
        })}
        {getDataFieldJob(data.jobType, data.jobStatusCode).map((table, index: number) => {
          return <TableJob job={data} data={dataShow} key={index} table={table} style={style} offerTypeList={offerTypeList} />;
        })}
      </div>
      <div className={style['manage-offer-thxbtn']}>
        <Link href={edit(data, false)}>
          <a className={style[`manage-offer-thxbtn__${data.jobStatusCode !== 1 ? 'disable' : 'edit'}`]}>編集</a>
        </Link>
        {data.jobType === 0 && (
          <button className={style['manage-offer-thxbtn__next']}>
            <Link href={edit(data, true)}>
              <a>コピーして新規登録</a>
            </Link>
          </button>
        )}
      </div>
    </>
  );
};

export default OfferDetail;
