// Hash-parity check: the TypeScript engine must produce byte-identical
// SHA-256 decision hashes and ruleset checksums to the Kotlin/JVM build.
// Expected values were computed from the JVM canonical payloads via sha256sum.
import { sha256Hex } from '../src/domain/sha256'
import { RULESET_2026_08_01 } from '../src/domain/defaultRulesets'
import { evaluate } from '../src/domain/rulesEngine'
import type { Member } from '../src/domain/models'
import { purposeByName } from '../src/domain/models'

let failed = 0
function check(name: string, actual: string, expected: string) {
  const ok = actual === expected
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}`)
  if (!ok) {
    console.log(`  expected: ${expected}\n  actual:   ${actual}`)
    failed++
  }
}

check(
  'sha256("hello")',
  sha256Hex('hello'),
  '2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824',
)

const member: Member = {
  memberId: 'DEMO-001',
  name: 'Ramesh Kumar Sharma',
  uan: '101294829104',
  totalBalancePaise: 8_200_000,
  employeeSharePaise: 4_100_000,
  employerSharePaise: 2_700_000,
  pensionSharePaise: 1_400_000,
  monthlyBasicPlusDaPaise: 2_500_000,
  membershipMonths: 96,
  kycStatus: 'VERIFIED',
  bankStatus: 'VERIFIED',
  aadharLinked: true,
  lastVerifiedAt: 'Today at 13:42 IST',
  freshness: 'FRESH',
  stateVersion: 17,
}

const record = evaluate(member, purposeByName('EDUCATION'), 4_000_000, RULESET_2026_08_01)
check(
  'decision hash (demo member, EDUCATION, Rs 40,000, ELIGIBLE)',
  record.decisionHash,
  '60aeef336259baf7a22e84c71fbfdf7ec1b7aa7afc2854974e0a7d69c1ce844b',
)
check('max eligible = 4,100,000 paise', String(record.maxEligibleAmountPaise), '4100000')

check(
  'ruleset EPFO_2026_08_01 checksum',
  RULESET_2026_08_01.sha256Checksum,
  'f9039f517e7cdb1f0e357324a8516f0a76a919287a0dcc8d2b59218c483cfc58',
)

// Determinism: 1,000 identical evaluations => 1 distinct hash
const hashes = new Set(Array.from({ length: 1000 }, () => evaluate(member, purposeByName('EDUCATION'), 4_000_000).decisionHash))
check('1,000 identical evaluations -> 1 hash', String(hashes.size), '1')

console.log(failed === 0 ? '\nALL PARITY CHECKS PASSED' : `\n${failed} CHECK(S) FAILED`)
process.exit(failed === 0 ? 0 : 1)
