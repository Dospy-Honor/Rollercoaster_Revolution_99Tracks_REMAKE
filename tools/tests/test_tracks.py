import struct,sys,unittest
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from tracks import unpack_resource,unpack_track_group

class TrackReaderTests(unittest.TestCase):
    def test_container_and_signed_track_deltas(self):
        track=struct.pack('>HBbbBbb',2,0,3,-2,128,-1,4)+b'END'
        group=bytes([1])+struct.pack('>I',0)+track
        resource=struct.pack('>III',12+len(group),1,12)+group
        result=unpack_track_group(unpack_resource(resource)[0])[0]
        self.assertEqual(result['points'],[[0,0],[18,-12],[12,12]])
        self.assertEqual(result['flags'],[0,128]);self.assertEqual(result['tail_base64'],'RU5E')
    def test_invalid_resource_offset_is_rejected(self):
        with self.assertRaises(ValueError):unpack_resource(struct.pack('>III',13,1,99)+b'x')
    def test_truncated_track_deltas_are_rejected(self):
        with self.assertRaises(ValueError):unpack_track_group(b'\x01\x00\x00\x00\x00\x00\x02\x01')
    def test_overlapping_tracks_are_rejected(self):
        with self.assertRaises(ValueError):unpack_track_group(b'\x02'+struct.pack('>II',4,0)+b'\x00'*10)

if __name__=='__main__':unittest.main()
