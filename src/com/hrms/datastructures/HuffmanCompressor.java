package com.hrms.datastructures;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanCompressor implements Serializable {

    private static class Node implements Comparable<Node>, Serializable {
        char ch;
        int freq;
        Node left, right;

        Node(char ch, int freq, Node left, Node right) {
            this.ch = ch;
            this.freq = freq;
            this.left = left;
            this.right = right;
        }

        public boolean isLeaf() {
            return (left == null) && (right == null);
        }

        @Override
        public int compareTo(Node that) {
            return this.freq - that.freq;
        }
    }

    private Map<Character, String> huffmanCodes = new HashMap<>();
    private Node root;
    private int encodedBits;
    public int getEncodedBits() { return encodedBits; }

    public byte[] compress(String text) {
        if (text == null || text.isEmpty()) {
            return new byte[0];
        }

        // Calculate frequencies
        Map<Character, Integer> freqMap = new HashMap<>();
        for (char c : text.toCharArray()) {
            freqMap.put(c, freqMap.getOrDefault(c, 0) + 1);
        }

        // Build Huffman Tree
        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (Map.Entry<Character, Integer> entry : freqMap.entrySet()) {
            pq.add(new Node(entry.getKey(), entry.getValue(), null, null));
        }

        if (pq.size() == 1) {
            pq.add(new Node('\0', 1, null, null));
        }

        while (pq.size() > 1) {
            Node left = pq.poll();
            Node right = pq.poll();
            Node parent = new Node('\0', left.freq + right.freq, left, right);
            pq.add(parent);
        }

        root = pq.poll();

        // Build codes
        huffmanCodes.clear();
        buildCode(root, "");

        // Compress
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            sb.append(huffmanCodes.get(c));
        }

        encodedBits = sb.length();
        return convertToByteArray(sb.toString());
    }

    private void buildCode(Node node, String s) {
        if (!node.isLeaf()) {
            buildCode(node.left, s + "0");
            buildCode(node.right, s + "1");
        } else {
            huffmanCodes.put(node.ch, s);
        }
    }

    public String decompress(byte[] compressedBytes, int originalLengthInBits) {
        if (compressedBytes.length == 0 || root == null) {
            return "";
        }

        String bitString = convertToBitString(compressedBytes, originalLengthInBits);
        StringBuilder result = new StringBuilder();
        Node current = root;

        for (int i = 0; i < bitString.length(); i++) {
            if (bitString.charAt(i) == '0') {
                current = current.left;
            } else {
                current = current.right;
            }

            if (current.isLeaf()) {
                result.append(current.ch);
                current = root;
            }
        }

        return result.toString();
    }

    private byte[] convertToByteArray(String bitString) {
        int len = bitString.length();
        byte[] bytes = new byte[(len + 7) / 8];
        for (int i = 0; i < len; i++) {
            if (bitString.charAt(i) == '1') {
                bytes[i / 8] |= (1 << (7 - (i % 8)));
            }
        }
        return bytes;
    }

    private String convertToBitString(byte[] bytes, int bitLength) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bitLength; i++) {
            int byteIndex = i / 8;
            int bitIndex = i % 8;
            boolean isBitSet = (bytes[byteIndex] & (1 << (7 - bitIndex))) != 0;
            sb.append(isBitSet ? "1" : "0");
        }
        return sb.toString();
    }
}
