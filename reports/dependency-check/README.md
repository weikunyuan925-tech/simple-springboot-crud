# OWASP Dependency-Check 扫描记录

## 1. 扫描信息

- 扫描日期：2026-12-11
- 工具：OWASP Dependency-Check Maven Plugin 13.0.0
- Java：17
- 扫描依赖数量：50
- 存在漏洞记录的依赖数量：0
- CVE 记录数量：0
- 扫描执行结果：BUILD SUCCESS

## 2. 扫描命令

mvn org.owasp:dependency-check-maven:13.0.0:check -DnvdMaxRetryCount=20 -DnvdApiDelay=5000

NVD API Key 通过环境变量 NVD_API_KEY 提供，未写入仓库。

## 3. 报告文件

最终扫描报告目录：reports/dependency-check/final-2026-12-11/

- dependency-check-report.html
- dependency-check-report.json

## 4. 历史报告

升级前报告：reports/dependency-check/before-upgrade/

升级后报告：reports/dependency-check/after-upgrade/

历史报告均予以保留，未被本次扫描覆盖。

## 5. 结果说明

本次扫描覆盖 50 个依赖，未发现漏洞记录或 CVE 记录。
该结果仅代表本次扫描工具及数据源在扫描时的检测结果，不代表项目不存在所有潜在安全风险。
