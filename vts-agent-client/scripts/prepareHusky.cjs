const { execFileSync, spawnSync } = require('node:child_process')
const { existsSync } = require('node:fs')
const path = require('node:path')

function prepare() {
  if (process.env.HUSKY === '0') return

  let root
  try {
    root = execFileSync('git', ['rev-parse', '--show-toplevel'], { encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] }).trim()
  } catch {
    return // Source archives have no Git hooks to install.
  }

  const configured = spawnSync('git', ['config', '--get', 'core.hooksPath'], { cwd: root, encoding: 'utf8' }).stdout.trim()
  if (configured && existsSync(path.resolve(root, configured))) {
    console.log('Preserved existing repository hooks: ' + configured)
    return
  }

  process.chdir(root)
  require('husky').install(path.relative(root, path.resolve(__dirname, '../.husky')))
}

prepare()
