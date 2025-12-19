# get languages list

此接口用于获取文案平台内置的语言列表, 后续 project 或者 resource 资源中都会有相关的字段与 Language 资源关联, 其中 limit 表示分页时每页的数量, 因为现在 languages 比较少,未来也不会超过 99 个, 所以设置为 99 时可以拉取到所有 languages.

```bash
curl 'https://meerkat.aftership.org/meerkat/v2/employee/languages?limit=99' \
  -H 'Accept: */*' \
  -H 'Accept-Language: zh-CN,zh;q=0.9,ja;q=0.8' \
  -H 'Cache-Control: no-cache' \
  -H 'Connection: keep-alive' \
  -H 'DNT: 1' \
  -H 'Origin: https://meerkat.automizely.org' \
  -H 'Pragma: no-cache' \
  -H 'Referer: https://meerkat.automizely.org/' \
  -H 'Sec-Fetch-Dest: empty' \
  -H 'Sec-Fetch-Mode: cors' \
  -H 'Sec-Fetch-Site: cross-site' \
  -H 'User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36' \
  -H 'authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJiUVJJakd5QjZMX1dJODd1ZW81dGhKdUdGNXZoZGdNc3NFZDNiLXd6WjY4In0.eyJleHAiOjE3NjYyMjg1NjMsImlhdCI6MTc2NjE0MjE2MywiYXV0aF90aW1lIjoxNzY2MTEwODMzLCJqdGkiOiJlOWViOTRhOC00MDhkLTQ5MmEtYWY5Zi05NDJmZTE3ZTk5ZTkiLCJpc3MiOiJodHRwczovL2FjY291bnRzLmFmdGVyc2hpcC5vcmcvYXV0aC9yZWFsbXMvZW1wbG95ZWUiLCJhdWQiOlsiYnJva2VyIiwiYWNjb3VudCJdLCJzdWIiOiJjOWYyN2MxNGQxNGQ0YmFmOWNmNWNjYTQ4NWFiYTM4NyIsInR5cCI6IkJlYXJlciIsImF6cCI6Im1lZXJrYXQiLCJub25jZSI6IjYzY2YxYzRhLWUzNzUtNDkwNi05MDg2LWQzNDBhNTEzYzBhMiIsInNlc3Npb25fc3RhdGUiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJhbGxvd2VkLW9yaWdpbnMiOlsiaHR0cHM6Ly9tZWVya2F0LmF1dG9taXplbHkub3JnIl0sInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJvZmZsaW5lX2FjY2VzcyIsInVtYV9hdXRob3JpemF0aW9uIl19LCJyZXNvdXJjZV9hY2Nlc3MiOnsiYnJva2VyIjp7InJvbGVzIjpbInJlYWQtdG9rZW4iXX0sImFjY291bnQiOnsicm9sZXMiOlsibWFuYWdlLWFjY291bnQiLCJtYW5hZ2UtYWNjb3VudC1saW5rcyIsInZpZXctcHJvZmlsZSJdfX0sInNjb3BlIjoib3BlbmlkIHByb2ZpbGUgZW1haWwiLCJzaWQiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJlbWFpbF92ZXJpZmllZCI6dHJ1ZSwibmFtZSI6IkNhaSBZYW8sIENhaSIsInByZWZlcnJlZF91c2VybmFtZSI6ImMueWFvQGFmdGVyc2hpcC5jb20iLCJnaXZlbl9uYW1lIjoiQ2FpIiwiZmFtaWx5X25hbWUiOiJZYW8sIENhaSIsInBpY3R1cmUiOiJodHRwczovL2xoMy5nb29nbGV1c2VyY29udGVudC5jb20vYS9BQ2c4b2NMYnNXdWFzMFNSNGxmV2hxV1E4Tzc5bHBnb0d0SVY4X0Q5WlVjNVNZUk80dGxYNjFRPXM5Ni1jIiwiZW1haWwiOiJjLnlhb0BhZnRlcnNoaXAuY29tIn0.YMrtZNKt6LY287jL-BWjQGpIS23F8ddYy6TOj9fbDk4Td2VnTCOFf2QCqB_VovPtCwBIk2Uv0WubpKsBpGdEVyeVkRqllm-xgf4hZuwSxMzCEgxVLdtmNAeQbnlLMbxy8bukOR_x0EotmDf0yHJThS7M6WtCUfXQ5SCWrzu_i17cbDEgZEz0uXFJj6jZJsLh9pN0U2hWbb9-EZeimP_hWr860NcpnT1smQzLhvCUCtmdrhRkr_rbVsCdgy5rcJw6Q_wL5oKzDNL9MscMplTpT2fnYpohLdakf0VaRMLSBOtmzURc76_67U0j2CwHtT07Cfsl-YHLNlRHHyXhyvy_Iw' \
  -H 'sec-ch-ua: "Google Chrome";v="143", "Chromium";v="143", "Not A(Brand";v="24"' \
  -H 'sec-ch-ua-mobile: ?0' \
  -H 'sec-ch-ua-platform: "macOS"'
```
接口会返回如下接口, 我们关注 projects 字段即可, 其中核心字段说明如下:
- language_id: 语言的 id, 其他资源可能存在关联该字段的值,以便找到对应的 Language 信息
- name: 语言的名称,一般用于展示
- code: 语言的代码, 一般用于标识语言, 例如 zh-Hans 表示简体中文, 其他资源可能存在关联该字段的值,比如 project 资源的 languages, 表示该 project 支持的语言列表
- description: 语言的描述
- created_at: 创建时间
- updated_at: 更新时间

```json
{
    "meta": {
        "code": 20000,
        "type": "OK",
        "message": "The request was successfully processed by AfterShip."
    },
    "data": {
        "languages": [
            {
                "language_id": "a10ffb70193a4fbbaff3521fc701ed56",
                "name": "简体中文",
                "code": "zh-Hans",
                "country_region": "cn",
                "created_at": "2023-06-18T15:46:35.564915Z",
                "updated_at": "2023-06-18T15:46:35.564915Z"
            },
            {
                "language_id": "bed9d99645974e99aee2d94328c07c2c",
                "name": "繁体中文",
                "code": "zh-Hant",
                "country_region": "hk",
                "created_at": "2023-06-18T15:46:54.024402Z",
                "updated_at": "2023-06-18T15:46:54.024402Z"
            }
        ],
        "pagination": {
            "total": 40,
            "page": 1,
            "limit": 99,
            "has_next_page": false
        }
    }
}
```

# get project list

此接口用于获取项目列表, 请求 curl 如下, 其中 limit 表示分页时每页的数量, 因为现在 projects 比较少,未来也不会超过 99 个, 所以设置为 99 时可以拉取到所有 projects.

```bash
curl 'https://meerkat.aftership.org/meerkat/v2/employee/projects?limit=99' \
-H 'Accept: */*' \
-H 'Accept-Language: zh-CN,zh;q=0.9,ja;q=0.8' \
-H 'Cache-Control: no-cache' \
-H 'Connection: keep-alive' \
-H 'DNT: 1' \
-H 'Origin: https://meerkat.automizely.org' \
-H 'Pragma: no-cache' \
-H 'Referer: https://meerkat.automizely.org/' \
-H 'Sec-Fetch-Dest: empty' \
-H 'Sec-Fetch-Mode: cors' \
-H 'Sec-Fetch-Site: cross-site' \
-H 'User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36' \
-H 'authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJiUVJJakd5QjZMX1dJODd1ZW81dGhKdUdGNXZoZGdNc3NFZDNiLXd6WjY4In0.eyJleHAiOjE3NjYyMjUwNzYsImlhdCI6MTc2NjEzODY3NiwiYXV0aF90aW1lIjoxNzY2MTEwODMzLCJqdGkiOiJiNWNmNzA3ZS02MjY1LTQ1ZjEtYjM5NC0yNTIyZDkwOTMxMDIiLCJpc3MiOiJodHRwczovL2FjY291bnRzLmFmdGVyc2hpcC5vcmcvYXV0aC9yZWFsbXMvZW1wbG95ZWUiLCJhdWQiOlsiYnJva2VyIiwiYWNjb3VudCJdLCJzdWIiOiJjOWYyN2MxNGQxNGQ0YmFmOWNmNWNjYTQ4NWFiYTM4NyIsInR5cCI6IkJlYXJlciIsImF6cCI6Im1lZXJrYXQiLCJub25jZSI6ImJmOTY4MDJlLWE5ZmYtNDkxMC04NjhiLWVhNGZjNjMzZmI4MSIsInNlc3Npb25fc3RhdGUiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJhbGxvd2VkLW9yaWdpbnMiOlsiaHR0cHM6Ly9tZWVya2F0LmF1dG9taXplbHkub3JnIl0sInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJvZmZsaW5lX2FjY2VzcyIsInVtYV9hdXRob3JpemF0aW9uIl19LCJyZXNvdXJjZV9hY2Nlc3MiOnsiYnJva2VyIjp7InJvbGVzIjpbInJlYWQtdG9rZW4iXX0sImFjY291bnQiOnsicm9sZXMiOlsibWFuYWdlLWFjY291bnQiLCJtYW5hZ2UtYWNjb3VudC1saW5rcyIsInZpZXctcHJvZmlsZSJdfX0sInNjb3BlIjoib3BlbmlkIHByb2ZpbGUgZW1haWwiLCJzaWQiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJlbWFpbF92ZXJpZmllZCI6dHJ1ZSwibmFtZSI6IkNhaSBZYW8sIENhaSIsInByZWZlcnJlZF91c2VybmFtZSI6ImMueWFvQGFmdGVyc2hpcC5jb20iLCJnaXZlbl9uYW1lIjoiQ2FpIiwiZmFtaWx5X25hbWUiOiJZYW8sIENhaSIsInBpY3R1cmUiOiJodHRwczovL2xoMy5nb29nbGV1c2VyY29udGVudC5jb20vYS9BQ2c4b2NMYnNXdWFzMFNSNGxmV2hxV1E4Tzc5bHBnb0d0SVY4X0Q5WlVjNVNZUk80dGxYNjFRPXM5Ni1jIiwiZW1haWwiOiJjLnlhb0BhZnRlcnNoaXAuY29tIn0.fn1qARZN2zvcw6_OorI70JFgSnH7m3JOJ9xPPXB-0A3HNAysj51dlXbOYg9i-lNIeNCc35kS7qH4ikjbV6pWlQEaG42VKDX-iMaOQ0TEDbzxmoauPyc5gTL4AnyUpcPZEpkeEUu1rYTHLGiCChqFEQiEY67cnlekj3IqzneGRfwMkQFgHBrbNAPzAS9zOrwBljQOrisGdOWgO9qHiyHh9PG-3L5K-mUC49JtegC1KHxbs2LDCuzpwQA8y1-_J3E-BGuLKQZM6zhlA3R5vNU7kgkvPi87M0hQeCkPd4YZz_EARQsV3K8uFv_VbmwrOnsvLmhnpZvUcXsnk3q3vLBNpA' \
-H 'sec-ch-ua: "Google Chrome";v="143", "Chromium";v="143", "Not A(Brand";v="24"' \
-H 'sec-ch-ua-mobile: ?0' \
-H 'sec-ch-ua-platform: "macOS"'
```

接口会返回如下结构, 我们关注 projects 字段,表示的就是 project 列表, 其中有一些核心字段,我们需要关注, 说明如下:
- project_id: 项目唯一标识, 用于后续操作
- name: 项目名称
- code: 项目代码, 用于后续操作
- languages: 项目支持的语言列表
- envs: 项目环境列表,不同 variant 可以部署到这些环境

```json
{
  "meta": {
    "code": 20000,
    "type": "OK",
    "message": "The request was successfully processed by AfterShip."
  },
  "data": {
    "projects": [
      {
        "project_id": "7aef006addbb4a0db9e36d521fdb14ce",
        "name": "Returns center - returns page",
        "code": "returns-center-returns-page",
        "languages": [
          "en",
          "nl",
          "pl",
          "tr",
          "da",
          "pt",
          "pt-pt",
          "de",
          "zh-Hant",
          "cs",
          "it",
          "sk",
          "ja",
          "fr",
          "es",
          "nb",
          "sv",
          "zh-Hans",
          "ar",
          "ko",
          "fr-ca"
        ],
        "default_language": "en",
        "auto_translate_languages": [
          "nl",
          "pl",
          "tr",
          "da",
          "pt",
          "de",
          "zh-Hant",
          "cs",
          "it",
          "sk",
          "ja",
          "fr",
          "es",
          "nb",
          "sv",
          "zh-Hans",
          "ar",
          "ko",
          "pt-pt",
          "fr-ca"
        ],
        "custom_language_mappings": {
          "cs-CZ": "cs",
          "da-DK": "da",
          "en-US": "en",
          "fr-CA": "fr-ca",
          "it-IT": "it",
          "ja-JP": "ja",
          "nb-NO": "nb",
          "nl-NL": "nl",
          "pl-PL": "pl",
          "pt-BR": "pt",
          "pt-PT": "pt-pt",
          "sk-SK": "sk",
          "sv-SE": "sv",
          "tr-TR": "tr"
        },
        "allow_business_override": true,
        "envs": [
          "production",
          "staging",
          "testing",
          "testing-incy",
          "testing-kiwi",
          "release-northstar",
          "release-banana",
          "release-incy",
          "development",
          "release-nike",
          "release-kiwi",
          "release-tidy",
          "release-core",
          "release-pear",
          "testing-pear"
        ],
        "account_email": ""
      },
      {
        "project_id": "b767c393c7e447418184ee682c40a821",
        "name": "returns-center-admin",
        "code": "returns-center-admin",
        "languages": [
          "en",
          "de",
          "es",
          "fr",
          "it",
          "ja",
          "zh-Hans",
          "zh-Hant"
        ],
        "default_language": "en",
        "auto_translate_languages": [
          "de",
          "es",
          "fr",
          "it",
          "ja",
          "zh-Hans",
          "zh-Hant"
        ],
        "custom_language_mappings": {},
        "allow_business_override": false,
        "envs": [
          "testing",
          "testing-incy",
          "release-core",
          "release-incy",
          "release-kiwi",
          "release-pear",
          "release-tidy",
          "release-nike",
          "development",
          "staging",
          "production",
          "testing-kiwi",
          "testing-pear",
          "release-sloe"
        ],
        "account_email": ""
      }
    ],
    "pagination": {
      "total": 30,
      "page": 1,
      "limit": 99,
      "has_next_page": false
    }
  }
}
```

# get variant list

此接口用于获取指定 project 的 variant, 请求 curl 如下, 其中 returns-center-returns-page 替换为具体的 project code, type 参数写死 unstable 暂无特殊含义.

```bash
curl 'https://meerkat.aftership.org/meerkat/v2/employee/projects/returns-center-returns-page/variants?type=unstable' \
  -H 'Accept: */*' \
  -H 'Accept-Language: zh-CN,zh;q=0.9,ja;q=0.8' \
  -H 'Cache-Control: no-cache' \
  -H 'Connection: keep-alive' \
  -H 'DNT: 1' \
  -H 'Origin: https://meerkat.automizely.org' \
  -H 'Pragma: no-cache' \
  -H 'Referer: https://meerkat.automizely.org/' \
  -H 'Sec-Fetch-Dest: empty' \
  -H 'Sec-Fetch-Mode: cors' \
  -H 'Sec-Fetch-Site: cross-site' \
  -H 'User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36' \
  -H 'authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJiUVJJakd5QjZMX1dJODd1ZW81dGhKdUdGNXZoZGdNc3NFZDNiLXd6WjY4In0.eyJleHAiOjE3NjYyMjUwNzYsImlhdCI6MTc2NjEzODY3NiwiYXV0aF90aW1lIjoxNzY2MTEwODMzLCJqdGkiOiJiNWNmNzA3ZS02MjY1LTQ1ZjEtYjM5NC0yNTIyZDkwOTMxMDIiLCJpc3MiOiJodHRwczovL2FjY291bnRzLmFmdGVyc2hpcC5vcmcvYXV0aC9yZWFsbXMvZW1wbG95ZWUiLCJhdWQiOlsiYnJva2VyIiwiYWNjb3VudCJdLCJzdWIiOiJjOWYyN2MxNGQxNGQ0YmFmOWNmNWNjYTQ4NWFiYTM4NyIsInR5cCI6IkJlYXJlciIsImF6cCI6Im1lZXJrYXQiLCJub25jZSI6ImJmOTY4MDJlLWE5ZmYtNDkxMC04NjhiLWVhNGZjNjMzZmI4MSIsInNlc3Npb25fc3RhdGUiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJhbGxvd2VkLW9yaWdpbnMiOlsiaHR0cHM6Ly9tZWVya2F0LmF1dG9taXplbHkub3JnIl0sInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJvZmZsaW5lX2FjY2VzcyIsInVtYV9hdXRob3JpemF0aW9uIl19LCJyZXNvdXJjZV9hY2Nlc3MiOnsiYnJva2VyIjp7InJvbGVzIjpbInJlYWQtdG9rZW4iXX0sImFjY291bnQiOnsicm9sZXMiOlsibWFuYWdlLWFjY291bnQiLCJtYW5hZ2UtYWNjb3VudC1saW5rcyIsInZpZXctcHJvZmlsZSJdfX0sInNjb3BlIjoib3BlbmlkIHByb2ZpbGUgZW1haWwiLCJzaWQiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJlbWFpbF92ZXJpZmllZCI6dHJ1ZSwibmFtZSI6IkNhaSBZYW8sIENhaSIsInByZWZlcnJlZF91c2VybmFtZSI6ImMueWFvQGFmdGVyc2hpcC5jb20iLCJnaXZlbl9uYW1lIjoiQ2FpIiwiZmFtaWx5X25hbWUiOiJZYW8sIENhaSIsInBpY3R1cmUiOiJodHRwczovL2xoMy5nb29nbGV1c2VyY29udGVudC5jb20vYS9BQ2c4b2NMYnNXdWFzMFNSNGxmV2hxV1E4Tzc5bHBnb0d0SVY4X0Q5WlVjNVNZUk80dGxYNjFRPXM5Ni1jIiwiZW1haWwiOiJjLnlhb0BhZnRlcnNoaXAuY29tIn0.fn1qARZN2zvcw6_OorI70JFgSnH7m3JOJ9xPPXB-0A3HNAysj51dlXbOYg9i-lNIeNCc35kS7qH4ikjbV6pWlQEaG42VKDX-iMaOQ0TEDbzxmoauPyc5gTL4AnyUpcPZEpkeEUu1rYTHLGiCChqFEQiEY67cnlekj3IqzneGRfwMkQFgHBrbNAPzAS9zOrwBljQOrisGdOWgO9qHiyHh9PG-3L5K-mUC49JtegC1KHxbs2LDCuzpwQA8y1-_J3E-BGuLKQZM6zhlA3R5vNU7kgkvPi87M0hQeCkPd4YZz_EARQsV3K8uFv_VbmwrOnsvLmhnpZvUcXsnk3q3vLBNpA' \
  -H 'sec-ch-ua: "Google Chrome";v="143", "Chromium";v="143", "Not A(Brand";v="24"' \
  -H 'sec-ch-ua-mobile: ?0' \
  -H 'sec-ch-ua-platform: "macOS"'
```

接口返回如下, 我们关注 variants 字段, 表示的就是 variant 列表, 其中有一些核心字段,我们需要关注, 说明如下:
- variant_id: variant 唯一标识, 用于后续操作
- project_code: variant 所属 project 代码
- active_envs: variant 活跃的环境列表, 必定是 get variant list 中返回的 envs 字段的子集
- variant_name: variant 名称
- updated_by: variant 最后更新人
- created_at: variant 创建时间
- updated_at: variant 更新时间

接口返回的 releases 字段, 表示已经发布到 production 环境的列表, 它们可以根据 variant_id 在 variants 中找到对应的 variant 信息. 对于已发布到 production 环境的 variant, 我们不需要展示到下拉列表中.
其中一些字段, 说明如下:
- variant_id: variant 唯一标识, 用于后续操作
- env: 肯定是 production 字符串
- version: 发布的版本号
- note: 发布的备注信息

```json
{
    "meta": {
        "code": 20000,
        "type": "OK",
        "message": "The request was successfully processed by AfterShip."
    },
    "data": {
        "variants": [
            {
                "variant_id": "17018e077aa34ab28e6694e20c04e000",
                "project_code": "returns-center-returns-page",
                "active_envs": [
                    "release-tidy",
                    "staging"
                ],
                "variant_name": "12-22",
                "updated_by": "zk.zhong@aftership.com",
                "need_sync_testing": false,
                "created_at": "2025-12-12T15:22:16.928127Z",
                "updated_at": "2025-12-19T09:33:28.986125Z"
            }
        ],
        "releases": [
            {
                "variant_id": "1ec3c1bb2573470ca7cc8375cbc15cf8",
                "env": "production",
                "type": "patch",
                "version": "0.19.7",
                "note": "[RTC-26121] Change to keep item from RMA details page"
            }
        ]
    }
}

```

# get resource list

该接口用于获取指定项目指定 variant 的资源列表.
page 表示分页的页码
limit 表示分页时每页的数量, 默认为 10, 最大为 100
如果不传 languages 参数, 则表示获取所有语言的资源列表, 如果传 language 参数,允许传入形如 pt,en 来获取指定语言的结果, 参数值只能是 get languages list 接口返回的 code. 
我们无法一次性拿到所有的资源, 需要分页获取,因此我们拿全部资源时,可以适当的增大 limit 的值, 例如 100, 200 等, 但是不要超过 1000, 否则会报错.

```bash
curl 'https://meerkat.aftership.org/meerkat/v2/employee/variants/a72892c89ba848568d0171f79853d753/resources?page=1&limit=10' \
  -H 'Accept: */*' \
  -H 'Accept-Language: zh-CN,zh;q=0.9,ja;q=0.8' \
  -H 'Cache-Control: no-cache' \
  -H 'Connection: keep-alive' \
  -H 'DNT: 1' \
  -H 'Origin: https://meerkat.automizely.org' \
  -H 'Pragma: no-cache' \
  -H 'Referer: https://meerkat.automizely.org/' \
  -H 'Sec-Fetch-Dest: empty' \
  -H 'Sec-Fetch-Mode: cors' \
  -H 'Sec-Fetch-Site: cross-site' \
  -H 'User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36' \
  -H 'authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJiUVJJakd5QjZMX1dJODd1ZW81dGhKdUdGNXZoZGdNc3NFZDNiLXd6WjY4In0.eyJleHAiOjE3NjYyMjg2ODcsImlhdCI6MTc2NjE0MjI4NywiYXV0aF90aW1lIjoxNzY2MTEwODMzLCJqdGkiOiJhNjQ4Mjg0NC1mMTE0LTRlOGUtOTA2OC1lZDU0YTdlNTQ2ZDUiLCJpc3MiOiJodHRwczovL2FjY291bnRzLmFmdGVyc2hpcC5vcmcvYXV0aC9yZWFsbXMvZW1wbG95ZWUiLCJhdWQiOlsiYnJva2VyIiwiYWNjb3VudCJdLCJzdWIiOiJjOWYyN2MxNGQxNGQ0YmFmOWNmNWNjYTQ4NWFiYTM4NyIsInR5cCI6IkJlYXJlciIsImF6cCI6Im1lZXJrYXQiLCJub25jZSI6ImE0YmJjOTIyLTcyNjEtNGUyMi1hOTg3LTJkOWQwYTUxNjM0ZSIsInNlc3Npb25fc3RhdGUiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJhbGxvd2VkLW9yaWdpbnMiOlsiaHR0cHM6Ly9tZWVya2F0LmF1dG9taXplbHkub3JnIl0sInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJvZmZsaW5lX2FjY2VzcyIsInVtYV9hdXRob3JpemF0aW9uIl19LCJyZXNvdXJjZV9hY2Nlc3MiOnsiYnJva2VyIjp7InJvbGVzIjpbInJlYWQtdG9rZW4iXX0sImFjY291bnQiOnsicm9sZXMiOlsibWFuYWdlLWFjY291bnQiLCJtYW5hZ2UtYWNjb3VudC1saW5rcyIsInZpZXctcHJvZmlsZSJdfX0sInNjb3BlIjoib3BlbmlkIHByb2ZpbGUgZW1haWwiLCJzaWQiOiJhNzM1MTJjNC0zMzI0LTQ5ZDEtYjcyZC0xMTQ3ZDA2NmUwYjYiLCJlbWFpbF92ZXJpZmllZCI6dHJ1ZSwibmFtZSI6IkNhaSBZYW8sIENhaSIsInByZWZlcnJlZF91c2VybmFtZSI6ImMueWFvQGFmdGVyc2hpcC5jb20iLCJnaXZlbl9uYW1lIjoiQ2FpIiwiZmFtaWx5X25hbWUiOiJZYW8sIENhaSIsInBpY3R1cmUiOiJodHRwczovL2xoMy5nb29nbGV1c2VyY29udGVudC5jb20vYS9BQ2c4b2NMYnNXdWFzMFNSNGxmV2hxV1E4Tzc5bHBnb0d0SVY4X0Q5WlVjNVNZUk80dGxYNjFRPXM5Ni1jIiwiZW1haWwiOiJjLnlhb0BhZnRlcnNoaXAuY29tIn0.DZrJqEJac2_VlcKAYF5rwDUQUbFs78hXYk9OJPdjVU059iZp1F8pvoHTo-q_fOEdOyOHf_o1x6AQwE_CKFUCTDGs1Fhh3LSa8evCsRaAZtT3pD57pXXzMDMQ9tgTFkQc2Vj0-SUkT8eh-EgmAKYSZkSAUPwnY5rm-Czrm9rTqq81XaJhI5Rl-sPT57D9QX8bVlRE4Y-RWmnZoS_Q5ZqUNLvvRcTKNLTYLB7NqrNkqXKh19fIbiXslphSpMIhPqv3Jye-QvqEs5BCudTWFvabGaGoQNqHeXjByIkHFgyayKoiCBHaEBibJLTY4iIr_PqHxBMNt3RfdlFliS30Se_HVw' \
  -H 'sec-ch-ua: "Google Chrome";v="143", "Chromium";v="143", "Not A(Brand";v="24"' \
  -H 'sec-ch-ua-mobile: ?0' \
  -H 'sec-ch-ua-platform: "macOS"'
```

接口返回如下, pagination 字段是分页信息字段,可以用于判断是否拉取完所有总医院. data 字段, 其中:
- variant_id 表示请求时传入的 variant_id, 
- results 字段表示资源列表, 每个资源包含 resource 和 translations 两个部分, 说明如下:
    - resource:
      - resource_id: 资源唯一标识, 用于后续操作
      - code: 资源代码, 用于后续操作, 在使用 i18n 时, 会根据 code 来获取对应的翻译内容, 比如 t('missingAddress.form.validate.firstName')
      - variant_id: 表示请求时传入的 variant_id
      - meta: 资源的元数据, 用于存储一些额外的信息, 比如资源的类型, 来源等
      - updated_by: 资源的更新人, 用于记录资源的更新历史
      - created_at: 资源的创建时间, 用于记录资源的创建历史
      - updated_at: 资源的更新时间, 用于记录资源的更新历史
    - translations
      - translation_id: 资源某个指定语言的翻译详情 id
      - resource_id: 资源 id,等同于 resource 下的 resource_id,同一个 resource 下的 translation 的 resource_id 都相同
      - language_code: 资源某个指定语言的翻译详情的语言代码
      - content: 资源某个指定语言的翻译详情的内容
      - source: 资源某个指定语言的翻译详情的来源, 可能的值有 manual, auto, machine 等
      - updated_by: 资源某个指定语言的翻译详情的更新人, 用于记录资源某个指定语言的翻译详情的更新历史
      - created_at: 资源某个指定语言的翻译详情的创建时间, 用于记录资源某个指定语言的翻译详情的创建历史
      - updated_at: 资源某个指定语言的翻译详情的更新时间, 用于记录资源某个指定语言的翻译详情的更新历史

```json
{
  "meta": {
    "code": 20000,
    "type": "OK",
    "message": "The request was successfully processed by AfterShip."
  },
  "data": {
    "variant_id": "a72892c89ba848568d0171f79853d753",
    "results": [
      {
        "resource": {
          "resource_id": "bf5715a38f104f64932d993a29065423",
          "code": "missingAddress.form.validate.firstName",
          "variant_id": "a72892c89ba848568d0171f79853d753",
          "allow_business_override": false,
          "metadata": "{}",
          "updated_by": "lj.chen@aftership.com",
          "created_at": "2025-11-14T11:48:15.528374Z",
          "updated_at": "0001-01-01T00:00:00Z"
        },
        "translations": [
          {
            "translation_id": "51ef1b557f4445288d7bd3237875a8c6",
            "resource_id": "bf5715a38f104f64932d993a29065423",
            "language_code": "pt",
            "content": "Insira o nome",
            "source": "manual",
            "updated_by": "lj.chen@aftership.com",
            "created_at": "0001-01-01T00:00:00Z",
            "updated_at": "2025-11-14T11:48:15.528374Z"
          },
          {
            "translation_id": "534f2c76d2bf40cf973a23b89b563ed4",
            "resource_id": "bf5715a38f104f64932d993a29065423",
            "language_code": "en",
            "content": "Enter a first name",
            "source": "manual",
            "updated_by": "lj.chen@aftership.com",
            "created_at": "0001-01-01T00:00:00Z",
            "updated_at": "2025-11-14T11:48:15.528374Z"
          },
          {
            "translation_id": "e6466046c7024d08b69e86646babb7b0",
            "resource_id": "bf5715a38f104f64932d993a29065423",
            "language_code": "zh-Hans",
            "content": "输入名",
            "source": "manual",
            "updated_by": "lj.chen@aftership.com",
            "created_at": "0001-01-01T00:00:00Z",
            "updated_at": "2025-11-14T11:48:15.528374Z"
          }
        ]
      },
      {
        "resource": {
          "resource_id": "d26d7f0c29754039a74c3f10ad3ad7f4",
          "code": "missingAddress.confirm.description",
          "variant_id": "a72892c89ba848568d0171f79853d753",
          "allow_business_override": false,
          "metadata": "{}",
          "updated_by": "lj.chen@aftership.com",
          "created_at": "2025-11-14T11:48:15.528374Z",
          "updated_at": "0001-01-01T00:00:00Z"
        },
        "translations": [
          {
            "translation_id": "149a9658d0004adfb496a535ef0147e3",
            "resource_id": "d26d7f0c29754039a74c3f10ad3ad7f4",
            "language_code": "zh-Hans",
            "content": "请检查并确保您的地址正确。",
            "source": "manual",
            "updated_by": "lj.chen@aftership.com",
            "created_at": "0001-01-01T00:00:00Z",
            "updated_at": "2025-11-14T11:48:15.528374Z"
          },
          {
            "translation_id": "1da0d8e5b4414272a683da76bcb650d9",
            "resource_id": "d26d7f0c29754039a74c3f10ad3ad7f4",
            "language_code": "pt",
            "content": "Por favor, revise e certifique-se de que seu endereço está correto.",
            "source": "manual",
            "updated_by": "lj.chen@aftership.com",
            "created_at": "0001-01-01T00:00:00Z",
            "updated_at": "2025-11-14T11:48:15.528374Z"
          },
          {
            "translation_id": "cd3eb9928700407ea6488f5d5096dab6",
            "resource_id": "d26d7f0c29754039a74c3f10ad3ad7f4",
            "language_code": "en",
            "content": "Please review and make sure your address is correct.",
            "source": "manual",
            "updated_by": "lj.chen@aftership.com",
            "created_at": "0001-01-01T00:00:00Z",
            "updated_at": "2025-11-14T11:48:15.528374Z"
          }
        ]
      }
    ],
    "pagination": {
      "total": 605,
      "page": 1,
      "limit": 10,
      "has_next_page": true
    }
  }
}
```