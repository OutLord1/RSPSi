package com.jagex.util;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import com.google.common.collect.Lists;

import com.jagex.chunk.Chunk;
import com.rspsi.misc.Vector2;

public class MultiMapEncoder {
	
	public static byte[] encode(List<Chunk> chunks) {
		return encode(chunks, 0);
	}

	public static byte[] encode(List<Chunk> chunks, int originX) {
		List<Chunk> loaded = chunks.stream().filter(Chunk::hasLoaded).collect(Collectors.toList());
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (DataOutputStream output = new DataOutputStream(bytes)) {
			output.writeInt(loaded.size());
			for (Chunk chunk : loaded) {
				byte[] objects = chunk.scenegraph.saveObjects(chunk);
				byte[] terrain = chunk.mapRegion.save_terrain_block(chunk);
				output.writeInt(chunk.objectMapId);
				output.writeInt(chunk.tileMapId);
				output.writeInt((chunk.offsetX - originX) / 64);
				output.writeInt(chunk.offsetY / 64);
				output.writeInt(objects.length);
				output.write(objects);
				output.writeInt(terrain.length);
				output.write(terrain);
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return bytes.toByteArray();
	}

	public static byte[] encodeShallow(List<Chunk> chunks) {
		ByteBuffer buffer = ByteBuffer.allocate(5_000_000);//5mb
		buffer.putInt(chunks.size());
		for(Chunk chunk : chunks) {
			if(chunk.hasLoaded()) {
				byte[] objectMap = chunk.objectMapData;
				byte[] tileMap = chunk.tileMapData;
				
				
				buffer.putInt(chunk.objectMapId);
				buffer.putInt(chunk.tileMapId);
				
				buffer.putInt(chunk.offsetX / 64);
				buffer.putInt(chunk.offsetY / 64);
				
				buffer.putInt(objectMap.length);
				buffer.put(objectMap);
				
				buffer.putInt(tileMap.length);
				buffer.put(tileMap);
				
			}
		}
		
		return Arrays.copyOf(buffer.array(), buffer.position());
	}

	public static Vector2 getSize(byte[] encoded) {
		ByteBuffer buffer = ByteBuffer.wrap(encoded);
		int size = buffer.getInt();

		int maximumX = 0;
		int maximumY = 0;
		for(int i = 0;i<size;i++) {
			buffer.getInt();
			buffer.getInt();

			int positionX = buffer.getInt();
			int positionY = buffer.getInt();

			if(positionX > maximumX)
				maximumX = positionX;
			if(positionY > maximumY)
				maximumY = positionY;

			buffer.get(new byte[buffer.getInt()]);
			buffer.get(new byte[buffer.getInt()]);

		}

		return new Vector2(maximumX, maximumY);
	}
	public static List<Chunk> decode(byte[] encoded){
		List<Chunk> chunks = Lists.newArrayList();
		ByteBuffer buffer = ByteBuffer.wrap(encoded);
		int size = buffer.getInt();
		if (size < 0 || size > buffer.remaining() / 24) {
			throw new IllegalArgumentException("Invalid map pack region count.");
		}
		
		for(int i = 0;i<size;i++) {
			int objectMapId = buffer.getInt();
			int tileMapId = buffer.getInt();
			
			int positionX = buffer.getInt();
			int positionY = buffer.getInt();
			
			int offsetX = Math.multiplyExact(positionX, 64);
			int offsetY = Math.multiplyExact(positionY, 64);
			Chunk chunk = new Chunk((positionX << 8) + positionY);
			chunk.offsetX = offsetX;
			chunk.offsetY = offsetY;
			chunk.objectMapData = readRegionData(buffer);
			chunk.tileMapData = readRegionData(buffer);
			chunk.objectMapId = objectMapId;
			chunk.tileMapId = tileMapId;
			
			System.out.println("Loaded chunk " + chunk.offsetX + " : " + chunk.offsetY + " IDS: " + chunk.objectMapId + " : " + chunk.tileMapId);
			chunks.add(chunk);
		}
		return chunks;
	}

	private static byte[] readRegionData(ByteBuffer buffer) {
		int length = buffer.getInt();
		if (length < 0 || length > buffer.remaining()) {
			throw new IllegalArgumentException("Invalid map pack region length.");
		}
		byte[] data = new byte[length];
		buffer.get(data);
		return data;
	}
}
