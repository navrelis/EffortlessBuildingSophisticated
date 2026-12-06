package sophisticated.building;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A client request is bounded while it is decoded: nothing is allocated for counts the server would refuse anyway. */
class BlockSetDecodeTest {

	private static FriendlyByteBuf buf() {
		return new FriendlyByteBuf(Unpooled.buffer());
	}

	@Test
	void hugeBlockCountIsRefusedBeforeAllocating() {
		FriendlyByteBuf buf = buf();
		buf.writeVarInt(0); //palette
		buf.writeVarInt(Integer.MAX_VALUE); //blocks
		assertThrows(DecoderException.class, () -> BlockSet.decode(buf, 10000, BlockSet.MAX_PALETTE));
	}

	@Test
	void negativeBlockCountIsRefused() {
		FriendlyByteBuf buf = buf();
		buf.writeVarInt(0);
		buf.writeVarInt(-1);
		assertThrows(DecoderException.class, () -> BlockSet.decode(buf, 10000, BlockSet.MAX_PALETTE));
	}

	@Test
	void hugePaletteIsRefusedBeforeAllocating() {
		FriendlyByteBuf buf = buf();
		buf.writeVarInt(Integer.MAX_VALUE);
		assertThrows(DecoderException.class, () -> BlockSet.decode(buf, 10000, BlockSet.MAX_PALETTE));
	}

	@Test
	void blockCountAboveTheConfiguredMaxIsRefused() {
		FriendlyByteBuf buf = buf();
		buf.writeVarInt(0);
		buf.writeVarInt(101);
		assertThrows(DecoderException.class, () -> BlockSet.decode(buf, 100, BlockSet.MAX_PALETTE));
	}

	@Test
	void paletteIndexOutsideThePaletteIsRefused() {
		FriendlyByteBuf buf = buf();
		buf.writeVarInt(0);
		buf.writeVarInt(1);
		buf.writeVarInt(0).writeVarInt(0).writeVarInt(0); //position
		buf.writeVarInt(3); //palette index
		assertThrows(DecoderException.class, () -> BlockSet.decode(buf, 100, BlockSet.MAX_PALETTE));
	}

	@Test
	void emptySetDecodes() {
		FriendlyByteBuf buf = buf();
		buf.writeVarInt(0);
		buf.writeVarInt(0);
		buf.writeBlockPos(new BlockPos(1, 2, 3)).writeBlockPos(new BlockPos(4, 5, 6)).writeBoolean(true);
		BlockSet set = BlockSet.decode(buf, 100, BlockSet.MAX_PALETTE);
		assertTrue(set.isEmpty());
		assertEquals(new BlockPos(1, 2, 3), set.firstPos);
	}

	//B4: only the client's working set is cut to the local player's limit; any other set (decoded, undo) is not
	@Test
	void aPlainSetIsNotLimited() {
		BlockSet set = new BlockSet();
		for (int i = 0; i < 20000; i++) set.add(new BlockEntry(new BlockPos(i, 0, 0)));
		assertEquals(20000, set.size());
	}
}
