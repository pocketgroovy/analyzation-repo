(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('messageReplaceValue',
        {
            'link': {
                start: '[link',
                end: '[/link]',
                search: /(\[link(?:\s+title\s*=\s*'([^']+)')?(?:\s+color\s*=\s*'([^']+)')?(?:\s+bold\s*=\s*'([^']+)')?\s*\])(((?!\[\/link\]).)*)(\[\/link\])/g,
                replace: function (match, p1, p2, p3, p4, p5) {
                    var fontWeight = p4 == 'true' ? "bold" : "normal";
                    return '<a class="' + (p5 ? 'linkId' : '') + '" href=\"' + p5 + '\" style=\"' + (p3 ? 'color:' + p3 : '') + '; font-weight:' + fontWeight + '; text-decoration: underline\">' + (p2 ? p2 : p5) + '<\/a>';
                }
            },
        });

    app.value('messageReplaceValueEnterprise',
        {
            'link': {
                start: '[link',
                end: '[/link]',
                search: /(\[link(?:\s+title\s*=\s*'([^']+)')?(?:\s+color\s*=\s*'([^']+)')?(?:\s+bold\s*=\s*'([^']+)')?\s*\])(((?!\[\/link\]).)*)(\[\/link\])/g,
                replace: function (match, p1, p2, p3, p4, p5) {
                    if(p5.includes('/cast/post')){
                        p5 = '/enterprise/message-client/report';
                    } else if(p5.includes('/client/job')){
                        if(p5.includes('tabReport')){
                            p5 = '/enterprise/create-offer?redirect=true&report=true';
                        } else {
                            p5 = '/enterprise/create-offer?redirect=true&post=true';
                        }
                    }
                    var fontWeight = p4 == 'true' ? "bold" : "normal";
                    return '<a class="' + (p5 ? 'linkId' : '') + '" href=\"' + p5 + '\" style=\"' + (p3 ? 'color:' + '#1faede' : '') + '; font-weight:' + fontWeight + '; text-decoration: underline\">' + (p2 ? p2 : p5) + '<\/a>';
                }
            },
        });

    app.value('messageReplaceValueWithAnchorTag',
        {
            'link': {
                start: '[link]',
                end: '[/link]',
                search: /(\[link\])(((?!\[\/link\]).)*)(\[\/link\])/g,
                replace: function (match, p1, p2) {
                    return '<a href=\"' + p2 + '\" style=\"text-decoration: underline\"><button style=\"padding: 12px;border-radius: 3px;background-color: #51b8b9;border: none;color: #fff;font-family: HiraginoSans-W6 !important;font-size: 13px;width: 160px;font-weight: normal;\">指名オファーを作成<\/button><\/a>';
                }
            },
        })
})();