export type Testament = "OLD" | "NEW";

export type TestamentFilterType = "ALL" | Testament;

export type TrackerBook = {
    code: string;
    name: string;
    testament: Testament;
    chapterCount: number;
    completedChapters: number[];
};

export type TrackerSummary = {
    completedChapters: number;
    totalChapters: number;
    completedBooks: number;
    totalBooks: number;
};

export type TrackerResponse = {
    summary: TrackerSummary;
    books: TrackerBook[];
};

export type VerseSegment = {
    verseNumber: number | null;
    text: string;
};

export type PassageLine = {
    indentLevel: number;
    segments: VerseSegment[];
};

export type PassageParagraph = {
    lines: PassageLine[];
};

export type PassageResponse = {
    reference: string;
    sections: PassageSection[];
};

export type PassageSection = {
    heading: string | null;
    paragraphs: PassageParagraph[];
};
