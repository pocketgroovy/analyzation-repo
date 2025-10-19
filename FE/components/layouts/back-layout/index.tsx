import { ReactNode } from 'react'
import { Box, Grid, IconButton, Stack, Typography } from '@mui/material'
import ArrowBackIosNewIcon from '@mui/icons-material/ArrowBackIosNew'

export type TCastLayoutProps = {
  title: string
  handleBack?: () => void
  children: ReactNode
}

const BackLayout: React.FC<TCastLayoutProps> = ({ title, handleBack, children }) => {
  return (
    <Stack flexDirection={'column'} rowGap={2.5} minHeight={'inherit'} sx={{ overflowY: 'auto' }}>
      <Stack
        alignItems={'center'}
        flexDirection={'row'}
        flexGrow={0}
        bgcolor={'#ffffff'}
        sx={{ boxShadow: '0 0 4px 0 rgba(0, 0, 0, 0.02)' }}
        padding={1}
      >
        <Box sx={{ flexGrow: 1 }}>
          <IconButton onClick={handleBack}>
            <ArrowBackIosNewIcon fontSize="small" />
          </IconButton>
        </Box>

        <Typography
          variant="caption"
          flexGrow={0}
          fontSize={16}
          color={'#323140'}
          fontWeight={500}
        >
          {title}
        </Typography>
        <Box sx={{ flexGrow: 1 }} />
      </Stack>
      <Grid container justifyContent={'center'} sx={{ flexGrow: 1 }}>
        <Grid item md={6} xs={12} sx={{ position: 'relative' }}>
          <Stack flexGrow={1} sx={{ position: 'absolute', top: 0, left: '0', width: '100%', minHeight: '100%' }}>
            {children}
          </Stack>
        </Grid>
      </Grid>
      <style global jsx>{`
        html {
          font-size: 16px;
        }
      `}</style>
    </Stack>
  )
}

export default BackLayout
