package main;

// =========================================================
// CLASS LƯU TRỮ DỮ LIỆU KỊCH BẢN (DIALOG NODE)
// =========================================================
public class DialogNode {
    public String id;
    public String text;
    public String[] nextIds; // Mảng chứa ID của các câu thoại/lựa chọn tiếp theo
    public String speakerName;

    public DialogNode(String id, String text, String[] nextIds, String speakerName) {
        this.id = id;
        this.text = text;
        this.nextIds = nextIds;
        this.speakerName = speakerName;
    }
}