'use strict';

const fs = require('node:fs');
const mode = process.argv[2];
if (!['ci', 'release'].includes(mode)) throw new Error('必须明确 ci 或 release 模式');
const properties = fs.readFileSync('gradle.properties', 'utf8');
function property(name) {
  const values = [...properties.matchAll(new RegExp('^' + name + '[ \t]*=[ \t]*(.*)$', 'gm'))];
  if (values.length > 1) throw new Error('gradle.properties 重复声明 ' + name);
  return values[0]?.[1].trim() || '';
}
const versionPattern = /^\d+\.\d+\.\d+(?:-[0-9A-Za-z][0-9A-Za-z.-]*)?$/;
const fallbackVersion = process.env.OVERRIDE_VERSION || property('uilibDependencyVersion') || property('uilibVersion') || '5.0.0-beta5';
const coreVersion = process.env.OVERRIDE_CORE_VERSION || property('uilibCoreVersion') || fallbackVersion;
const platformVersion = process.env.OVERRIDE_PLATFORM_VERSION || property('uilibPlatformVersion') || fallbackVersion;
const repository = process.env.OVERRIDE_REPOSITORY || '';
if (/[\r\n]/.test(repository)) throw new Error('Maven 仓地址不能包含换行');
for (const dependencyVersion of [coreVersion, platformVersion]) {
  if (!/^[A-Za-z0-9][A-Za-z0-9._+-]*$/.test(dependencyVersion)) throw new Error('上游版本格式无效');
  if (!repository && !versionPattern.test(dependencyVersion)) throw new Error('公开 Release 下载需要精确上游版本');
}
if (mode === 'release') {
  const tag = process.env.RELEASE_TAG || '';
  if (!/^\d+\.\d+\.\d+(?:-[0-9A-Za-z][0-9A-Za-z.-]*)?$/.test(tag)) throw new Error('发布 tag 格式无效');
  if (process.env.CONFIRM !== 'PUBLISH ' + tag) throw new Error('确认短语必须为 PUBLISH ' + tag);
}
const group = process.env.OVERRIDE_GROUP || property('uilibGroup');
function dependencyGroup(version) {
  return Number(version.split('.')[0]) >= 5 ? 'asia.quanhuzeyu.uilib' : 'club.heiqi.uilib';
}
const coreGroup = process.env.OVERRIDE_CORE_GROUP || property('uilibCoreGroup') || group || dependencyGroup(coreVersion);
const platformGroup = process.env.OVERRIDE_PLATFORM_GROUP || property('uilibPlatformGroup') || group || dependencyGroup(platformVersion);
for (const selectedGroup of [group, coreGroup, platformGroup].filter(Boolean)) {
  if (!/^[A-Za-z0-9_]+(?:[.-][A-Za-z0-9_]+)*$/.test(selectedGroup)) throw new Error('Maven group 格式无效');
}
const output = { coreVersion, platformVersion, group, coreGroup, platformGroup };
if (mode === 'release') {
  output.prerelease = String(process.env.RELEASE_TAG.includes('-'));
} else {
  output.repository = repository;
  output.download = String(!repository);
  // 显式覆盖继续走原来源校验；开发提交只交给锁定提交基线。
  const overridden = ['OVERRIDE_VERSION', 'OVERRIDE_CORE_VERSION', 'OVERRIDE_PLATFORM_VERSION',
    'OVERRIDE_GROUP', 'OVERRIDE_CORE_GROUP', 'OVERRIDE_PLATFORM_GROUP', 'OVERRIDE_REPOSITORY']
    .some(name => Boolean(process.env[name]));
  output.baseline = String(!overridden && process.env.ALLOW_BASELINE === 'true' &&
    [coreVersion, platformVersion].some(version => /-\d+-g[0-9a-f]+(?:$|[.-])/.test(version)));
}
fs.appendFileSync(process.env.GITHUB_OUTPUT, Object.entries(output).map(([key, value]) => key + '=' + value + '\n').join(''));
