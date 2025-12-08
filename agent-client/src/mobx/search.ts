import { action, makeAutoObservable, observable } from 'mobx'

export class SearchStore {
  constructor() {
    makeAutoObservable(this)
  }
  @observable searchParams: any = {}

  @action
  setSearchParams = (params: any) => {
    this.searchParams = params
  }

  @action
  getSearchParams = () => {
    return this.searchParams
  }

  // ========== 全局页面初始化执行 ================
}

const search = new SearchStore()

export default search
