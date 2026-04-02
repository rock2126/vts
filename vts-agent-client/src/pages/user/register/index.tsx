import SwitchPcOrWapLayout from '@/layouts/SwitchPcOrWapLayout'

import WelcomeScreen from '@/pages/webapp/pages/Register'
import PCIndex from './index.pc'

export default () => <SwitchPcOrWapLayout pcComponent={<PCIndex />} wapComponent={<WelcomeScreen />} />
