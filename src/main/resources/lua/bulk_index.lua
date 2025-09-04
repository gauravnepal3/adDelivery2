-- ARGV:
--   1  = campaignId
--   2  = bidCents
--   3  = remainingCents
--   4  = countryIds csv
--   5  = languageIds csv
--   6  = deviceIds csv
--   7  = osIds csv
--   8  = browserIds csv
--   9  = iabIds csv
--   10 = ipAllow csv
--   11 = ipBlock csv
--   12 = domAllow csv (lowercased)
--   13 = domBlock csv (lowercased)

local id   = ARGV[1]
local score= tonumber(ARGV[2])
local rem  = ARGV[3]

redis.call('HSET', 'campaign:budget:'..id, 'remaining', rem)
redis.call('SET', 'campaign:delta:'..id, '0')

local function splitcsv(s)
  if (s == nil) or (s == '') then return {} end
  local t = {}
  for v in string.gmatch(s, '([^,]+)') do table.insert(t, v) end
  return t
end

local function zaddMembers(prefix, arr)
  for i=1,#arr do
    redis.call('ZADD', prefix..arr[i], score, id)
  end
end

zaddMembers('z:c:', splitcsv(ARGV[4]))
zaddMembers('z:l:', splitcsv(ARGV[5]))
zaddMembers('z:d:', splitcsv(ARGV[6]))
zaddMembers('z:o:', splitcsv(ARGV[7]))

local br = splitcsv(ARGV[8]); if #br > 0 then redis.call('DEL','a:br:'..id); redis.call('SADD','a:br:'..id, unpack(br)) end
local iab= splitcsv(ARGV[9]); if #iab> 0 then redis.call('DEL','a:iab:'..id); redis.call('SADD','a:iab:'..id, unpack(iab)) end

local ipa= splitcsv(ARGV[10]); if #ipa>0 then redis.call('DEL','a:ip:'..id); redis.call('SADD','a:ip:'..id, unpack(ipa)) end
local ipb= splitcsv(ARGV[11]); if #ipb>0 then redis.call('DEL','b:ip:'..id); redis.call('SADD','b:ip:'..id, unpack(ipb)) end

local dma= splitcsv(ARGV[12]); if #dma>0 then redis.call('DEL','a:dom:'..id); redis.call('SADD','a:dom:'..id, unpack(dma)) end
local dmb= splitcsv(ARGV[13]); if #dmb>0 then redis.call('DEL','b:dom:'..id); redis.call('SADD','b:dom:'..id, unpack(dmb)) end

return 1