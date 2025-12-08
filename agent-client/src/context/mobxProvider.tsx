import React from 'react'

import agentStore from '../mobx/agent'
import globalStore from '../mobx/global'
import searchStore from '../mobx/search'
import walletStore from '../mobx/wallet/index'

class Stores {
  global = globalStore
  wallet = walletStore
  agent = agentStore
  search = searchStore
}
export const stores = new Stores()

const StoresContext = React.createContext<Stores>(stores)
export const StoresProvider = ({ children }: any) => {
  return <StoresContext.Provider value={stores}>{children}</StoresContext.Provider>
}
export const useStores = (): Stores => React.useContext(StoresContext)
