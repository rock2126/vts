import global from './global'
import ws from './ws'

const stores = {
  ws,
  global
}

export type Stores = typeof stores

export default stores
