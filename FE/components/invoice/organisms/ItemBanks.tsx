import { Divider, Stack } from '@mui/material'
import { ItemBank } from '../molecules'
import { Fragment } from 'react'

export type TItemBank = {
  code: string
  name: string
}
export type TItemBanksProps = {
  selectedItem?: TItemBank
  itemBanks: Array<TItemBank>
  handleClickItem?: (item: TItemBank) => void
}

const ItemBanks = ({ itemBanks, selectedItem, handleClickItem }: TItemBanksProps) => {
  return (
    <Stack
      flexDirection={'column'}
      bgcolor={'#ffffff'}
      borderTop={'1px solid #f0f0f6'}
      borderBottom={'1px solid #f0f0f6'}
    >
      {itemBanks?.map((item, idx) => (
        <Fragment key={idx}>
          <ItemBank
            title={item.name}
            onClick={() => handleClickItem?.(item)}
            selected={selectedItem?.code === item.code}
          />
          {idx < itemBanks.length - 1 && <Divider sx={{ borderColor: '#f0f0f6' }} />}
        </Fragment>
      ))}
    </Stack>
  )
}

export default ItemBanks
