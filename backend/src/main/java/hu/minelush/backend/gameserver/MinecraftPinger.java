package hu.minelush.backend.gameserver;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

// lekérdezi az amit maga a minecraft lista is kiír
@Component
public class MinecraftPinger {
    private static final int TIMEOUT_MS = 2000;
    private static final int MAX_RESPONSE = 64 * 1024;

    private final ObjectMapper json;

    public MinecraftPinger(ObjectMapper json) {
        this.json = json;
    }

    public ServerStatus ping(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // csak állapotkérés, belépni nem akarunk
            ByteArrayOutputStream handshake = new ByteArrayOutputStream();
            DataOutputStream h = new DataOutputStream(handshake);
            h.writeByte(0x00);
            writeVarInt(h, -1);
            writeString(h, host);
            h.writeShort(port);
            writeVarInt(h, 1);
            writePacket(out, handshake.toByteArray());

            // állapotkérés: üres csomag
            writePacket(out, new byte[] {0x00});

            // a válasz egy JSON, a player számot olvassuk ki
            readVarInt(in);
            int packetId = readVarInt(in);
            int jsonLength = readVarInt(in);
            if (packetId != 0x00 || jsonLength <= 0 || jsonLength > MAX_RESPONSE) {
                return ServerStatus.OFFLINE;
            }
            byte[] bytes = new byte[jsonLength];
            in.readFully(bytes);

            JsonNode root = json.readTree(new String(bytes, StandardCharsets.UTF_8));
            return new ServerStatus(true, root.path("players").path("online").asInt(0));
        } catch (IOException | RuntimeException e) {
            // ha nem fut, vagy nem elérhető, vagy nem válaszol akkor egyszerűen offlinenak jelezkük
            return ServerStatus.OFFLINE;
        }
    }

    private static void writePacket(DataOutputStream out, byte[] payload) throws IOException {
        writeVarInt(out, payload.length);
        out.write(payload);
        out.flush();
    }

    private static void writeString(DataOutputStream out, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            byte part = (byte) (value & 0x7F);
            value >>>= 7;
            if (value != 0) {
                part |= (byte) 0x80;
            }
            out.writeByte(part);
        } while (value != 0);
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int result = 0;
        int shift = 0;
        byte part;
        do {
            if (shift > 28) {
                throw new IOException("Túl hosszú VarInt");
            }
            part = in.readByte();
            result |= (part & 0x7F) << shift;
            shift += 7;
        } while ((part & 0x80) != 0);
        return result;
    }
}
