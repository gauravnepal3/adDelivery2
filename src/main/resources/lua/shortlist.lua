-- shortlist.lua (safe, scoped)
-- KEYS[1..4] = z:c:{cid}, z:l:{lid}, z:d:{did}, z:o:{oid}
-- KEYS[5]    = rrKey (to make tmp key unique-ish)
-- ARGV       = [budgetPref, deltaPref, ip, domain, browserId, iabId]

local zc, zl, zd, zo = KEYS[1], KEYS[2], KEYS[3], KEYS[4]
local rrKey = KEYS[5]

local budgetPref = ARGV[1]
local deltaPref  = ARGV[2]
local ip         = ARGV[3]
local domain     = ARGV[4]
local browserId  = ARGV[5]
local iabId      = ARGV[6]

-- helpers (no references to budgetKey/deltaKey here)
local function set_sz(k)
  local n = redis.call('SCARD', k)
  if (not n) then return 0 else return tonumber(n) end
end

local function isAllowed(k, v)
  local n = set_sz(k)
  if n == 0 then return true end
  if (not v) or (v == '') then return false end
  if redis.call('SISMEMBER', k, '*') == 1 then return true end
  return redis.call('SISMEMBER', k, v) == 1
end

local function isBlocked(k, v)
  local n = set_sz(k)
  if n == 0 then return false end
  if (not v) or (v == '') then return false end
  return redis.call('SISMEMBER', k, v) == 1
end

-- Build a tiny tmp shortlist via intersection (score = MAX)
local seq = redis.call('INCR', 'tmp:seq')
local tmp = 'tmp:inter:' .. rrKey .. ':' .. tostring(seq)
redis.call('ZINTERSTORE', tmp, 4, zc, zl, zd, zo, 'AGGREGATE', 'MAX')
redis.call('EXPIRE', tmp, 1)

local top = redis.call('ZREVRANGE', tmp, 0, 0, 'WITHSCORES')
if (not top) or (#top == 0) then return {0} end

local id = top[1]
local score = tonumber(top[2])

-- keys for this candidate
local allowIpKey   = 'a:ip:'   .. id
local blockIpKey   = 'b:ip:'   .. id
local allowDomKey  = 'a:dom:'  .. id
local blockDomKey  = 'b:dom:'  .. id
local allowBrKey   = 'a:br:'   .. id
local allowIabKey  = 'a:iab:'  .. id

-- Enforce per-campaign constraints (negative codes for diagnostics)
if not isAllowed(allowBrKey, browserId) then return {-1} end
if not isAllowed(allowIabKey, iabId)     then return {-2} end
if not isAllowed(allowIpKey,  ip)        then return {-3} end
if not isAllowed(allowDomKey, domain)    then return {-4} end
if isBlocked(blockIpKey,  ip)            then return {-5} end
if isBlocked(blockDomKey, domain)        then return {-6} end

-- budget keys must be declared *after* id is known
local budgetKey = budgetPref .. id
local deltaKey  = deltaPref  .. id

local rem = redis.call('HGET', budgetKey, 'remaining')
if not rem then return {-7} end
local remNum = tonumber(rem)
if remNum < score then return {-8} end

local newRem = remNum - score
redis.call('HSET', budgetKey, 'remaining', tostring(newRem))
redis.call('INCRBY', deltaKey, score)
redis.call('SADD', 'campaign:touched', id)

if newRem <= 0 then return {2, id, 0} end
return {1, id, newRem}