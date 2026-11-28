import "./CopyrightNotice.css";

const paragraph1 = "ESV® Bible (The Holy Bible, English Standard Version®), copyright © 2001 by Crossway, a publishing ministry of Good News Publishers. Used by permission. All rights reserved."
const paragraph2 = "The Holy Bible, English Standard Version (ESV) is adapted from the Revised Standard Version of the Bible, copyright Division of Christian Education of the National Council of the Churches of Christ in the U.S.A. All rights reserved."
const paragraph3 = "For information on how the ESV can be quoted, please visit our "

export function CopyrightNotice() {
    return (
        <footer className="passage-copyright">
            <p>{paragraph1}</p>
            <p>{paragraph2}</p>
            <p>
                {paragraph3}
                <a href="https://www.crossway.org/permissions/" target="_blank" rel="noopener noreferrer">
                    permission site
                </a>
                .
            </p>
        </footer>
    );
}
