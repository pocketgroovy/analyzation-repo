import { Divider, Stack } from '@mui/material'
import { ItemBank } from '../molecules'
import { Fragment } from 'react'

export type TBranch = {
  branchCode: string
  branchName: string
  bankName: string
  bankCode: string
}

export type TItemBrandsProps = {
  selectedItem?: TBranch
  branches: Array<TBranch>
  handleClickItem: (item: TBranch) => void
}
const ItemBrands = ({ selectedItem, branches, handleClickItem }: TItemBrandsProps) => {
  return (
    <Stack
      flexDirection={'column'}
      bgcolor={'#ffffff'}
      borderTop={'1px solid #f0f0f6'}
      borderBottom={'1px solid #f0f0f6'}
    >
      {branches.map((branch, idx) => (
        <Fragment key={idx}>
          <ItemBank
            selected={selectedItem?.branchCode === branch.branchCode}
            title={branch.branchName}
            subTitle={branch.bankName}
            onClick={() => handleClickItem(branch)}
          />
          {idx < branches.length - 1 && <Divider sx={{ borderColor: '#f0f0f6' }} />}
        </Fragment>
      ))}
    </Stack>
  )
}

export default ItemBrands
